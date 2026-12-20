package services

import (
	"regexp"
	"strings"

	"mywaifu-backend/models"
)

var (
	punctRegex = regexp.MustCompile(`[^\p{L}\p{N}\s]+`)
	spaceRegex = regexp.MustCompile(`\s+`)
)

func CalculateTier(count int) string {
	switch {
	case count <= 0:
		return "bebas halu"
	case count == 1:
		return "setia"
	case count == 2:
		return "wibu"
	case count >= 3 && count <= 5:
		return "raja harem"
	case count >= 6 && count <= 10:
		return "karbit pemula"
	case count >= 11 && count <= 15:
		return "karbit asli"
	case count >= 16 && count <= 20:
		return "sesepuh karbit"
	default:
		return "dewa anime"
	}
}

func CalculateUniqueWordCount(text string) int {
	if strings.TrimSpace(text) == "" {
		return 0
	}

	cleaned := punctRegex.ReplaceAllString(strings.ToLower(text), " ")
	cleaned = strings.TrimSpace(spaceRegex.ReplaceAllString(cleaned, " "))

	if cleaned == "" {
		return 0
	}

	words := strings.Split(cleaned, " ")
	uniqueMap := make(map[string]bool)
	for _, word := range words {
		if word != "" {
			uniqueMap[word] = true
		}
	}
	return len(uniqueMap)
}

func CalculateScorePerWaifu(uniqueWords int) int {
	return uniqueWords * 10
}

func GeneratePlayerDataJson(playerName string, waifus []models.Waifu) models.PlayerDataJson {
	perWaifuList := make([]models.PerWaifuJson, 0, len(waifus))
	totalScore := 0

	for _, w := range waifus {
		uniqueWords := CalculateUniqueWordCount(w.Reason)
		score := CalculateScorePerWaifu(uniqueWords)
		totalScore += score

		perWaifuList = append(perWaifuList, models.PerWaifuJson{
			WaifuID:         w.ID,
			UniqueWordCount: uniqueWords,
			Score:           score,
		})
	}

	tier := CalculateTier(len(waifus))

	return models.PlayerDataJson{
		PlayerName:         playerName,
		WaifuCount:         len(waifus),
		Tier:               tier,
		HallucinationScore: totalScore,
		PerWaifu:           perWaifuList,
	}
}

func ComparePlayers(p1, p2 models.PlayerDataJson) models.BattleResponse {
	var result string
	var winner string

	if p1.HallucinationScore > p2.HallucinationScore {
		result = "Menang!"
		winner = p1.PlayerName
	} else if p1.HallucinationScore < p2.HallucinationScore {
		result = "Kalah!"
		winner = p2.PlayerName
	} else {
		result = "Seri!"
		winner = "Draw"
	}

	return models.BattleResponse{
		Winner:  winner,
		Result:  result,
		Player1: p1,
		Player2: p2,
	}
}
