#!/bin/zsh
# 生成识字 App 所需的全部 TTS 音频（外部 TTS flash 模型）
set -e
TTS=$TTS_SCRIPT
OUT=$PWD/assets/audio
MODEL=<TTS_MODEL>
mkdir -p "$OUT"

gen() {
  local name="$1" text="$2" voice="$3" rate="$4" pitch="$5" volume="$6"
  echo "[生成] $name"
  python3 "$TTS" "$text" --model "$MODEL" --voice "$voice" \
    --rate "$rate" --pitch "$pitch" --volume "$volume" \
    --output "$OUT/$name.mp3" 2>&1 | tail -2
}

# 开场：女声温和
gen "intro_01"   "小腿盘盘坐"                       <TTS_VOICE>   1.28 1.00 58
# 延时 6 秒由 App 控制
gen "intro_02"   "开始学习识字"                     <TTS_VOICE>   1.00 1.02 58

# 十关讲解：女声，吐字清晰略慢
gen "learn_tian" "天，读tiān，天空的天。抬头看一看，蓝蓝的天空。" <TTS_VOICE> 0.92 1.00 58
gen "learn_di"   "地，读dì，大地的地。我们的脚下，是宽厚的大地。" <TTS_VOICE> 0.92 1.00 58
gen "learn_ren"  "人，读rén，人们的人。站得直直的，就是一个'人'字。" <TTS_VOICE> 0.92 1.00 58
gen "learn_ni"   "你，读nǐ，你们的你。对面站着的，就是你。" <TTS_VOICE> 0.92 1.00 58
gen "learn_wo"   "我，读wǒ，我们的我。指着自己，就是我。" <TTS_VOICE> 0.92 1.00 58
gen "learn_ta"   "他，读tā，他们的他。说的是另外一个人。" <TTS_VOICE> 0.92 1.00 58
gen "learn_yi"   "一，读yī，一个的一。短短一横，就是数字一。" <TTS_VOICE> 0.92 1.00 58
gen "learn_er"   "二，读èr，第二的二。两横排好，就是数字二。" <TTS_VOICE> 0.92 1.00 58
gen "learn_san"  "三，读sān，三个的三。三横排好，就是数字三。" <TTS_VOICE> 0.92 1.00 58
gen "learn_si"   "四，读sì，四个的四。四四方方一扇窗，就是数字四。" <TTS_VOICE> 0.92 1.00 58

# 闯关提问
gen "quiz_prompt" "小朋友，这个字读什么呢？"           <TTS_VOICE>   0.95 1.02 58

# 四种回应：音色 + 语速音调组合表达情感
gen "fb_correct" "答对了，太棒了！"                  <TTS_VOICE>    1.18 1.12 68
gen "fb_wrong"   "答错了，没关系，我们再来一次。"     <TTS_VOICE>   0.88 0.96 50
gen "fb_retry"   "再来一次吧，你可以的。"             <TTS_VOICE> 1.06 1.05 60
gen "fb_next"    "真棒，我们进入下一关。"             <TTS_VOICE>   1.05 1.05 60

echo "=== 生成完成 ==="
ls -lh "$OUT"/*.mp3
