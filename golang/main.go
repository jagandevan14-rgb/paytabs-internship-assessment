package main

import (
	"crypto/sha256"
	"crypto/subtle"
	"encoding/json"
	"fmt"
	"io"
	"log"
	"math"
	"net/http"
	"sync"
	"time"
)

type Card struct {
	CardNumber string
	CardHolder string
	PinHash    [32]byte
	Balance    int64
	Status     string
}
type Request struct {
	CardNumber string `json:"cardNumber"`
	PIN        string `json:"pin"`
	Type       string `json:"type"`
	Amount     int64  `json:"amount"`
}
type Transaction struct {
	ID         string    `json:"transactionId"`
	CardNumber string    `json:"cardNumber"`
	Type       string    `json:"type"`
	Amount     int64     `json:"amount"`
	Status     string    `json:"status"`
	Timestamp  time.Time `json:"timestamp"`
}

const maxUnknownAttempts = 100

type Engine struct {
	unknownAttempts []Transaction
	mu              sync.Mutex
	cards           map[string]*Card
	history         map[string][]Transaction
	sequence        uint64
}

func newEngine() *Engine {
	return &Engine{cards: map[string]*Card{"4123456789012345": {"4123456789012345", "John Doe", sha256.Sum256([]byte("1234")), 1000, "ACTIVE"}, "4123456789012346": {"4123456789012346", "Blocked Demo", sha256.Sum256([]byte("1234")), 1000, "BLOCKED"}}, history: make(map[string][]Transaction)}
}
func write(w http.ResponseWriter, code int, v any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(code)
	json.NewEncoder(w).Encode(v)
}
func failure(w http.ResponseWriter, code int, resp, message string) {
	write(w, code, map[string]string{"status": "FAILED", "respCode": resp, "message": message})
}
func (e *Engine) process(w http.ResponseWriter, r *http.Request) {
	var q Request
	d := json.NewDecoder(http.MaxBytesReader(w, r.Body, 4096))
	d.DisallowUnknownFields()
	if d.Decode(&q) != nil || d.Decode(new(any)) != io.EOF {
		failure(w, 400, "12", "Invalid request")
		return
	}
	e.mu.Lock()
	defer e.mu.Unlock()
	e.sequence++
	t := Transaction{fmt.Sprintf("TXN-%012d", e.sequence), q.CardNumber, q.Type, q.Amount, "FAILED", time.Now().UTC()}
	c, ok := e.cards[q.CardNumber]

	defer func() {
		if ok {
			e.history[q.CardNumber] = append(e.history[q.CardNumber], t)
			return
		}

		if len(e.unknownAttempts) >= maxUnknownAttempts {
			copy(e.unknownAttempts, e.unknownAttempts[1:])
			e.unknownAttempts[len(e.unknownAttempts)-1] = t
		} else {
			e.unknownAttempts = append(e.unknownAttempts, t)
		}
	}()
	if !ok || c.Status != "ACTIVE" {
		failure(w, 400, "05", "Invalid card")
		return
	}
	hash := sha256.Sum256([]byte(q.PIN))
	if subtle.ConstantTimeCompare(hash[:], c.PinHash[:]) != 1 {
		failure(w, 400, "06", "Invalid PIN")
		return
	}
	if q.Type != "withdraw" && q.Type != "topup" {
		failure(w, 400, "12", "Invalid transaction type")
		return
	}
	if q.Amount <= 0 {
		failure(w, 400, "13", "Invalid amount")
		return
	}
	if q.Type == "withdraw" {
		if q.Amount > c.Balance {
			failure(w, 400, "99", "Insufficient balance")
			return
		}
		c.Balance -= q.Amount
	} else {
		if q.Amount > math.MaxInt64-c.Balance {
			failure(w, 400, "13", "Amount exceeds balance limit")
			return
		}
		c.Balance += q.Amount
	}
	t.Status = "SUCCESS"
	write(w, 200, map[string]any{"status": "SUCCESS", "respCode": "00", "balance": c.Balance})
}
func (e *Engine) balance(w http.ResponseWriter, r *http.Request) {
	e.mu.Lock()
	defer e.mu.Unlock()
	n := r.PathValue("cardNumber")
	c, ok := e.cards[n]
	if !ok {
		failure(w, 404, "05", "Invalid card")
		return
	}
	write(w, 200, map[string]any{"cardNumber": n, "balance": c.Balance})
}
func (e *Engine) transactions(w http.ResponseWriter, r *http.Request) {
	e.mu.Lock()
	defer e.mu.Unlock()
	n := r.PathValue("cardNumber")
	if _, ok := e.cards[n]; !ok {
		failure(w, 404, "05", "Invalid card")
		return
	}
	records := e.history[n]
	if records == nil {
		records = []Transaction{}
	}
	write(w, 200, records)
}
func (e *Engine) routes() http.Handler {
	m := http.NewServeMux()
	m.HandleFunc("POST /api/transaction", e.process)
	m.HandleFunc("GET /api/card/balance/{cardNumber}", e.balance)
	m.HandleFunc("GET /api/card/transactions/{cardNumber}", e.transactions)
	return m
}
func main() {
	s := &http.Server{Addr: "127.0.0.1:8080", Handler: newEngine().routes(), ReadHeaderTimeout: 5 * time.Second, ReadTimeout: 10 * time.Second, WriteTimeout: 10 * time.Second}
	log.Println("Listening on http://127.0.0.1:8080")
	log.Fatal(s.ListenAndServe())
}
