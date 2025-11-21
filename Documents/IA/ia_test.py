import torch
from torch.nn import functional as F
from transformers import AutoModelForCausalLM, AutoTokenizer
import os

# -------------------------------------------------------------
# 1. Configuration
# -------------------------------------------------------------
model_name = "dbddv01/gpt2-french-small"  # modèle public français
checkpoint_path = "gpt2_french_dialogue_checkpoint.pth"
device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
print(f"Device utilisé : {device}")

# -------------------------------------------------------------
# 2. Charger modèle et tokenizer
# -------------------------------------------------------------
tokenizer = AutoTokenizer.from_pretrained(model_name)
tokenizer.pad_token = tokenizer.eos_token  # nécessaire pour padding

model = AutoModelForCausalLM.from_pretrained(model_name).to(device)
optimizer = torch.optim.Adam(model.parameters(), lr=5e-5)

# Charger checkpoint si existant
start_step = 0
if os.path.exists(checkpoint_path):
    print("Chargement du checkpoint existant...")
    checkpoint = torch.load(checkpoint_path, map_location=device)
    model.load_state_dict(checkpoint["model_state_dict"])
    optimizer.load_state_dict(checkpoint["optimizer_state_dict"])
    start_step = checkpoint.get("step", 0)
    print(f"Checkpoint chargé à l'étape {start_step}")

# -------------------------------------------------------------
# 3. Charger les dialogues de référence
# -------------------------------------------------------------
with open("data.txt", "r", encoding="utf-8") as f:
    reference_texts = [line.strip() for line in f if line.strip()]

# -------------------------------------------------------------
# 4. Fonction de génération avec log_probs et affichage token par token
# -------------------------------------------------------------
def generate_with_logprobs(prompt, max_length=50, temperature=1.0):
    model.train()
    inputs = tokenizer(prompt, return_tensors="pt").to(device)
    idx = inputs["input_ids"]
    log_probs_list = []

    generated_text = ""  # pour afficher en direct

    for _ in range(max_length):
        outputs = model(idx)
        logits = outputs.logits
        probs = F.softmax(logits[:, -1, :] / temperature, dim=-1)
        dist = torch.distributions.Categorical(probs)
        next_token = dist.sample()
        log_prob = dist.log_prob(next_token)
        log_probs_list.append(log_prob)
        idx = torch.cat([idx, next_token.unsqueeze(-1)], dim=-1)

        # Affichage du token généré en direct
        token_str = tokenizer.decode(next_token)
        print(token_str, end="", flush=True)
        generated_text += token_str

        # Stop si EOS généré
        if next_token.item() == tokenizer.eos_token_id:
            break

    print()  # saut de ligne après la séquence
    return generated_text, torch.stack(log_probs_list)

# -------------------------------------------------------------
# 5. Reward basé sur fidélité et mots-clés
# -------------------------------------------------------------
def reward_function(text, references):
    distances = [levenshtein_distance(text.lower(), ref.lower()) for ref in references]
    min_distance = min(distances) if distances else len(text)
    fidelity_score = 1.0 - (min_distance / max(len(text), 1))

    keywords = ["bonjour", "merci", "aide", "s'il te plaît", "au revoir"]
    keyword_score = sum([1.0 for k in keywords if k in text.lower()])

    length_score = min(len(text)/100.0, 1.0)

    return fidelity_score + keyword_score + length_score

def levenshtein_distance(a, b):
    m, n = len(a), len(b)
    dp = [[0]*(n+1) for _ in range(m+1)]
    for i in range(m+1):
        dp[i][0] = i
    for j in range(n+1):
        dp[0][j] = j
    for i in range(1, m+1):
        for j in range(1, n+1):
            dp[i][j] = dp[i-1][j-1] if a[i-1]==b[j-1] else 1 + min(dp[i-1][j-1], dp[i-1][j], dp[i][j-1])
    return dp[m][n]

# -------------------------------------------------------------
# 6. Boucle d'entraînement avec affichage
# -------------------------------------------------------------
num_steps = 500
save_every = 100

for step in range(start_step, start_step + num_steps):
    batch_loss = 0.0
    rewards = []

    for prompt in reference_texts:
        print(f"\n--- Step {step}, prompt : {prompt} ---")
        sample_text, log_probs = generate_with_logprobs(prompt, max_length=50)
        r = reward_function(sample_text, reference_texts)
        rewards.append(r)

        # REINFORCE : somme des log_probs
        batch_loss += -torch.sum(log_probs) * r

    # Baseline : moyenne des rewards pour réduire variance
    rewards_tensor = torch.tensor(rewards, device=device)
    baseline = rewards_tensor.mean()
    batch_loss = batch_loss - baseline

    optimizer.zero_grad()
    batch_loss.backward()
    optimizer.step()

    print(f"Step {step}, Loss ≈ {batch_loss.item():.2f}, Reward moyen ≈ {baseline.item():.2f}")
    print('-'*80)

    if step % save_every == 0 and step != start_step:
        torch.save({
            "model_state_dict": model.state_dict(),
            "optimizer_state_dict": optimizer.state_dict(),
            "step": step
        }, checkpoint_path)
        print(f"Checkpoint sauvegardé à l'étape {step}\n")

# -------------------------------------------------------------
# 7. Sauvegarde finale
# -------------------------------------------------------------
torch.save({
    "model_state_dict": model.state_dict(),
    "optimizer_state_dict": optimizer.state_dict(),
    "step": start_step + num_steps
}, checkpoint_path)
print("Entraînement terminé et checkpoint sauvegardé !")
