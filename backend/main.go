package main

import (
	"fmt"
	"log"
	"net/http"
	"os"

	"mywaifu-backend/handlers"
)

func main() {
	store := handlers.NewServerStore()

	// Static file server for uploaded images
	os.MkdirAll("./uploads", os.ModePerm)
	http.Handle("/uploads/", http.StripPrefix("/uploads/", http.FileServer(http.Dir("./uploads"))))

	// API Endpoints
	http.HandleFunc("/api/waifus", func(w http.ResponseWriter, r *http.Request) {
		enableCORS(w)
		if r.Method == http.MethodOptions {
			return
		}
		switch r.Method {
		case http.MethodGet:
			store.GetWaifusHandler(w, r)
		case http.MethodPost:
			store.AddWaifuHandler(w, r)
		case http.MethodDelete:
			store.DeleteWaifuHandler(w, r)
		default:
			http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
		}
	})

	http.HandleFunc("/api/player/json", func(w http.ResponseWriter, r *http.Request) {
		enableCORS(w)
		if r.Method == http.MethodOptions {
			return
		}
		store.ExportPlayerJsonHandler(w, r)
	})

	http.HandleFunc("/api/battle", func(w http.ResponseWriter, r *http.Request) {
		enableCORS(w)
		if r.Method == http.MethodOptions {
			return
		}
		store.BattleHandler(w, r)
	})

	port := os.Getenv("PORT")
	if port == "" {
		port = "8080"
	}
	fmt.Printf("Server mywaifu backend berjalan di port %s\n", port)
	log.Fatal(http.ListenAndServe(":"+port, nil))
}

func enableCORS(w http.ResponseWriter) {
	w.Header().Set("Access-Control-Allow-Origin", "*")
	w.Header().Set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS")
	w.Header().Set("Access-Control-Allow-Headers", "Content-Type, Authorization")
}
