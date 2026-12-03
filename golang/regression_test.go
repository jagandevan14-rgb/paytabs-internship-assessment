package main

import (
	"encoding/json"
	"fmt"
	"math"
	"net/http/httptest"
	"strings"
	"sync"
	"testing"
)

func submitTransaction(e *Engine, card, pin, kind string, amount int64) string {
	body := fmt.Sprintf(
		`{"cardNumber":%q,"pin":%q,"type":%q,"amount":%d}`,
		card, pin, kind, amount,
	)

	w := httptest.NewRecorder()
	e.routes().ServeHTTP(w, httptest.NewRequest(
		"POST", "/api/transaction", strings.NewReader(body),
	))

	var response struct {
		RespCode string `json:"respCode"`
	}

	if json.Unmarshal(w.Body.Bytes(), &response) != nil {
		return "INVALID_RESPONSE"
	}

	return response.RespCode
}

func TestUnknownCardHistoryLimit(t *testing.T) {
	e := newEngine()

	for i := 0; i < 1000; i++ {
		card := fmt.Sprintf("4999%012d", i)

		if code := submitTransaction(e, card, "1234", "withdraw", 1); code != "05" {
			t.Fatalf("Expected 05, received %s", code)
		}
	}

	if len(e.history) != 0 {
		t.Fatal("Unknown cards created history map entries")
	}

	if len(e.unknownAttempts) != maxUnknownAttempts {
		t.Fatalf("Unexpected rejection count: %d", len(e.unknownAttempts))
	}

	first := e.unknownAttempts[0]
	last := e.unknownAttempts[maxUnknownAttempts-1]

	if first.CardNumber != fmt.Sprintf("4999%012d", 900) ||
		last.CardNumber != fmt.Sprintf("4999%012d", 999) {
		t.Fatal("Rejection log did not retain the latest attempts")
	}

	for _, record := range e.unknownAttempts {
		if record.Status != "FAILED" {
			t.Fatal("Unknown-card attempt was not marked FAILED")
		}
	}

	t.Log("1000 unknown-card attempts; only 100 retained")
}

func TestBlockedCard(t *testing.T) {
	e := newEngine()
	card := "4123456789012346"

	if code := submitTransaction(e, card, "1234", "withdraw", 100); code != "05" {
		t.Fatalf("Expected 05, received %s", code)
	}

	if e.cards[card].Balance != 1000 {
		t.Fatal("Blocked card balance changed")
	}

	if len(e.history[card]) != 1 || e.history[card][0].Status != "FAILED" {
		t.Fatal("Blocked card failure was not recorded")
	}
}

func TestNegativeAmount(t *testing.T) {
	e := newEngine()
	card := "4123456789012345"

	if code := submitTransaction(e, card, "1234", "topup", -100); code != "13" {
		t.Fatalf("Expected 13, received %s", code)
	}

	if e.cards[card].Balance != 1000 {
		t.Fatal("Negative amount changed balance")
	}
}

func TestBalanceOverflow(t *testing.T) {
	e := newEngine()
	card := "4123456789012345"

	e.cards[card].Balance = math.MaxInt64 - 10

	if code := submitTransaction(e, card, "1234", "topup", 100); code != "13" {
		t.Fatalf("Expected 13, received %s", code)
	}

	if e.cards[card].Balance != math.MaxInt64-10 {
		t.Fatal("Balance overflow occurred")
	}
}

func TestConcurrentWithdrawals(t *testing.T) {
	e := newEngine()
	card := "4123456789012345"

	var wg sync.WaitGroup
	results := make(chan string, 20)

	for i := 0; i < 20; i++ {
		wg.Add(1)

		go func() {
			defer wg.Done()
			results <- submitTransaction(e, card, "1234", "withdraw", 100)
		}()
	}

	wg.Wait()
	close(results)

	successful, failed := 0, 0

	for code := range results {
		switch code {
		case "00":
			successful++
		case "99":
			failed++
		default:
			t.Fatalf("Unexpected response code: %s", code)
		}
	}

	if successful != 10 || failed != 10 {
		t.Fatalf("Unexpected results: success=%d failed=%d", successful, failed)
	}

	if e.cards[card].Balance != 0 {
		t.Fatal("Incorrect final balance")
	}

	if len(e.history[card]) != 20 {
		t.Fatal("Transaction history is incomplete")
	}

	t.Log("20 concurrent withdrawals: 10 successful, 10 declined, balance 0")
}

func TestMalformedJSON(t *testing.T) {
	e := newEngine()
	w := httptest.NewRecorder()

	e.routes().ServeHTTP(w, httptest.NewRequest(
		"POST", "/api/transaction",
		strings.NewReader(`{"cardNumber":`),
	))

	var response struct {
		RespCode string `json:"respCode"`
	}

	if err := json.Unmarshal(w.Body.Bytes(), &response); err != nil {
		t.Fatal(err)
	}

	if w.Code != 400 || response.RespCode != "12" {
		t.Fatalf("Unexpected response: %s", w.Body.String())
	}

	if len(e.history) != 0 || len(e.unknownAttempts) != 0 {
		t.Fatal("Malformed JSON created transaction records")
	}
}
