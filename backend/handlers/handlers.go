package handlers

import (
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"sync"
	"time"

	"mywaifu-backend/models"
	"mywaifu-backend/services"
)

const MaxWaifuLimit = 30
const MaxImageSizeBytes = 1 * 1024 * 1024 // 1 MB

type ServerStore struct {
	mu         sync.RWMutex
	playerName string
	waifus     []models.Waifu
}

func NewServerStore() *ServerStore {
	return &ServerStore{
		playerName: "Player",
		waifus:     make([]models.Waifu, 0),
	}
}

func (s *ServerStore) GetWaifusHandler(w http.ResponseWriter, r *http.Request) {
	s.mu.RLock()
	defer s.mu.RUnlock()

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(s.waifus)
}

func (s *ServerStore) AddWaifuHandler(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodPost {
		http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
		return
	}

	s.mu.Lock()
	if len(s.waifus) >= MaxWaifuLimit {
		s.mu.Unlock()
		http.Error(w, "Maksimal 30 waifu telah tercapai", http.StatusBadRequest)
		return
	}
	s.mu.Unlock()

	// Parse multipart form max 10MB to read header, but strictly enforce 1MB on file size
	if err := r.ParseMultipartForm(10 << 20); err != nil {
		http.Error(w, "Gagal membaca form upload", http.StatusBadRequest)
		return
	}

	name := r.FormValue("name")
	reason := r.FormValue("reason")
	if name == "" || reason == "" {
		http.Error(w, "Nama dan alasan tidak boleh kosong", http.StatusBadRequest)
		return
	}

	file, header, err := r.FormFile("image")
	if err != nil {
		http.Error(w, "File gambar wajib diunggah", http.StatusBadRequest)
		return
	}
	defer file.Close()

	// Check 1MB size limit strictly
	if header.Size > MaxImageSizeBytes {
		http.Error(w, "Ukuran gambar melebihi batas 1 MB", http.StatusBadRequest)
		return
	}

	// Save image file
	uploadDir := "./uploads"
	os.MkdirAll(uploadDir, os.ModePerm)
	fileName := fmt.Sprintf("%d_%s", time.Now().UnixNano(), filepath.Base(header.Filename))
	filePath := filepath.Join(uploadDir, fileName)

	out, err := os.Create(filePath)
	if err != nil {
		http.Error(w, "Gagal menyimpan gambar", http.StatusInternalServerError)
		return
	}
	defer out.Close()

	if _, err := io.Copy(out, file); err != nil {
		http.Error(w, "Gagal menulis file gambar", http.StatusInternalServerError)
		return
	}

	waifu := models.Waifu{
		ID:        fmt.Sprintf("w_%d", time.Now().UnixNano()),
		Name:      name,
		Reason:    reason,
		ImagePath: "/uploads/" + fileName,
		CreatedAt: time.Now().UnixMilli(),
	}

	s.mu.Lock()
	s.waifus = append(s.waifus, waifu)
	s.mu.Unlock()

	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(http.StatusCreated)
	json.NewEncoder(w).Encode(waifu)
}

func (s *ServerStore) DeleteWaifuHandler(w http.ResponseWriter, r *http.Request) {
	id := r.URL.Query().Get("id")
	if id == "" {
		http.Error(w, "ID waifu wajib diisi", http.StatusBadRequest)
		return
	}

	s.mu.Lock()
	defer s.mu.Unlock()

	newList := make([]models.Waifu, 0, len(s.waifus))
	for _, item := range s.waifus {
		if item.ID != id {
			newList = append(newList, item)
		}
	}
	s.waifus = newList

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(map[string]string{"status": "deleted"})
}

func (s *ServerStore) ExportPlayerJsonHandler(w http.ResponseWriter, r *http.Request) {
	s.mu.RLock()
	defer s.mu.RUnlock()

	data := services.GeneratePlayerDataJson(s.playerName, s.waifus)

	w.Header().Set("Content-Type", "application/json")
	w.Header().Set("Content-Disposition", fmt.Sprintf("attachment; filename=\"%s.json\"", s.playerName))
	json.NewEncoder(w).Encode(data)
}

func (s *ServerStore) BattleHandler(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodPost {
		http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
		return
	}

	var req models.BattleRequest
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, "Format JSON battle tidak valid", http.StatusBadRequest)
		return
	}

	resp := services.ComparePlayers(req.Player1, req.Player2)

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(resp)
}
