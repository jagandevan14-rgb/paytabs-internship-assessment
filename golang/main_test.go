package main

import (
	"encoding/json"
	"fmt"
	"net/http/httptest"
	"strings"
	"testing"
)

func TestTransactions(t *testing.T) {
	e := newEngine()
	h := e.routes()
	for _, c := range []struct {
		card, pin, kind string
		amount          int
		code            string
		balance         int64
	}{{"4123456789012345", "1234", "withdraw", 200, "00", 800}, {"4123456789012345", "1234", "topup", 100, "00", 900}, {"4123456789012345", "0000", "withdraw", 1, "06", 900}, {"4123456789012345", "1234", "withdraw", 901, "99", 900}, {"4123456789012345", "1234", "withdraw", 0, "13", 900}, {"4123456789012345", "1234", "other", 1, "12", 900}, {"4123456789012346", "1234", "withdraw", 1, "05", 900}, {"unknown", "1234", "withdraw", 1, "05", 900}} {
		w := httptest.NewRecorder()
		h.ServeHTTP(w, httptest.NewRequest("POST", "/api/transaction", strings.NewReader(fmt.Sprintf(`{"cardNumber":%q,"pin":%q,"type":%q,"amount":%d}`, c.card, c.pin, c.kind, c.amount))))
		var v map[string]any
		json.Unmarshal(w.Body.Bytes(), &v)
		if v["respCode"] != c.code || e.cards["4123456789012345"].Balance != c.balance {
			t.Fatalf("unexpected result %s", w.Body.String())
		}
	}
	w := httptest.NewRecorder()
	h.ServeHTTP(w, httptest.NewRequest("GET", "/api/card/transactions/4123456789012345", nil))
	var records []Transaction
	if json.Unmarshal(w.Body.Bytes(), &records) != nil || len(records) != 6 || records[2].Status != "FAILED" || strings.Contains(w.Body.String(), `"pin"`) {
		t.Fatal(w.Body.String())
	}
	w = httptest.NewRecorder()
	h.ServeHTTP(w, httptest.NewRequest("GET", "/api/card/balance/4123456789012345", nil))
	if !strings.Contains(w.Body.String(), `"balance":900`) {
		t.Fatal(w.Body.String())
	}
}
