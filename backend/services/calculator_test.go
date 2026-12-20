package services

import (
	"testing"
)

func TestCalculateTier(t *testing.T) {
	tests := []struct {
		count    int
		expected string
	}{
		{0, "bebas halu"},
		{1, "setia"},
		{2, "wibu"},
		{3, "raja harem"},
		{5, "raja harem"},
		{6, "karbit pemula"},
		{10, "karbit pemula"},
		{11, "karbit asli"},
		{15, "karbit asli"},
		{16, "sesepuh karbit"},
		{20, "sesepuh karbit"},
		{21, "dewa anime"},
		{30, "dewa anime"},
	}

	for _, tt := range tests {
		got := CalculateTier(tt.count)
		if got != tt.expected {
			t.Errorf("CalculateTier(%d) = %s; want %s", tt.count, got, tt.expected)
		}
	}
}

func TestCalculateUniqueWordCount(t *testing.T) {
	text := "Saya suka dia!! Karena dia sangat cantik... Cantik sekali!"
	got := CalculateUniqueWordCount(text)
	// Unique words: "saya", "suka", "dia", "karena", "sangat", "cantik", "sekali" -> 7
	if got != 7 {
		t.Errorf("CalculateUniqueWordCount() = %d; want 7", got)
	}
}
