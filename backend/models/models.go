package models

type Waifu struct {
	ID        string `json:"id"`
	Name      string `json:"name"`
	Reason    string `json:"reason"`
	ImagePath string `json:"image_path"`
	CreatedAt int64  `json:"created_at"`
}

type PerWaifuJson struct {
	WaifuID         string `json:"waifu_id"`
	UniqueWordCount int    `json:"unique_word_count"`
	Score           int    `json:"score"`
}

type PlayerDataJson struct {
	PlayerName        string         `json:"player_name"`
	WaifuCount        int            `json:"waifu_count"`
	Tier              string         `json:"tier"`
	HallucinationScore int           `json:"hallucination_score"`
	PerWaifu          []PerWaifuJson `json:"per_waifu"`
}

type BattleRequest struct {
	Player1 PlayerDataJson `json:"player1"`
	Player2 PlayerDataJson `json:"player2"`
}

type BattleResponse struct {
	Winner string         `json:"winner"` // "Menang!", "Kalah!", or "Seri!"
	Result string         `json:"result"`
	Player1 PlayerDataJson `json:"player1"`
	Player2 PlayerDataJson `json:"player2"`
}
