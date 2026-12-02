// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
package main

import (
	"crypto/tls"
	"database/sql"
	"fmt"
	"html/template"
	"io"
	"net/http"
	"os/exec"

	_ "github.com/mattn/go-sqlite3"
)

// CWE-798: hardcoded credentials
const dbPassword = "hardcoded-secret-password-123"

var db *sql.DB

// CWE-89: SQL injection via string concatenation
func userHandler(w http.ResponseWriter, r *http.Request) {
	name := r.URL.Query().Get("name")
	query := fmt.Sprintf("SELECT role FROM users WHERE name = '%s'", name)
	rows, err := db.Query(query)
	if err != nil {
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}
	defer rows.Close()

	for rows.Next() {
		var role string
		rows.Scan(&role)
		fmt.Fprintf(w, "User role: %s\n", role)
	}
}

// CWE-78: OS command injection via unescaped shell execution
func pingHandler(w http.ResponseWriter, r *http.Request) {
	host := r.URL.Query().Get("host")
	out, err := exec.Command("sh", "-c", "ping -c 1 "+host).CombinedOutput()
	if err != nil {
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}
	w.Write(out)
}

// CWE-79: Cross-Site Scripting (XSS) via unescaped HTML template rendering
func greetHandler(w http.ResponseWriter, r *http.Request) {
	name := r.URL.Query().Get("name")
	tmpl, _ := template.New("greet").Parse(fmt.Sprintf("<h1>Hello %s</h1>", name))
	tmpl.Execute(w, nil)
}

// CWE-295 / CWE-918: Insecure TLS configuration (skip verification) + SSRF
func proxyHandler(w http.ResponseWriter, r *http.Request) {
	targetURL := r.URL.Query().Get("url")
	tr := &http.Transport{
		TLSClientConfig: &tls.Config{InsecureSkipVerify: true},
	}
	client := &http.Client{Transport: tr}
	resp, err := client.Get(targetURL)
	if err != nil {
		http.Error(w, err.Error(), http.StatusInternalServerError)
		return
	}
	defer resp.Body.Close()
	io.Copy(w, resp.Body)
}

// CWE-601: Open Redirect
func redirectHandler(w http.ResponseWriter, r *http.Request) {
	target := r.URL.Query().Get("to")
	http.Redirect(w, r, target, http.StatusFound)
}

func main() {
	var err error
	db, err = sql.Open("sqlite3", ":memory:")
	if err != nil {
		panic(err)
	}
	db.Execute("CREATE TABLE users (name TEXT, role TEXT)")

	http.HandleFunc("/user", userHandler)
	http.HandleFunc("/ping", pingHandler)
	http.HandleFunc("/greet", greetHandler)
	http.HandleFunc("/proxy", proxyHandler)
	http.HandleFunc("/redirect", redirectHandler)

	http.ListenAndServe(":8080", nil)
}
