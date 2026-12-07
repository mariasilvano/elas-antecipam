# Gera a base simulada de vendas de maquininha (vendas_maquininha.csv e lojistas.csv)
# Golpes (~4% das vendas):
#   A) venda alta, parcelada em 8x a 12x, digitada, de madrugada
#   B) teste de cartão: várias vendas do mesmo cartão em poucos minutos
#   C) valor muito acima do ticket médio da loja
import numpy as np
import pandas as pd

SEED = 42  # semente fixa: sempre gera a mesma base
rng = np.random.default_rng(SEED)

INICIO = pd.Timestamp("2026-05-01")
FIM = pd.Timestamp("2026-10-31 23:59")
N_LOJISTAS = 60
N_VENDAS_NORMAIS = 6200

# Lojistas
CATEGORIAS = {
    # ticket mín, ticket máx, abre, fecha, peso
    "salao_de_beleza": (60, 180, 9, 20, 1.0),
    "padaria": (15, 45, 6, 21, 1.2),
    "loja_de_roupas": (90, 260, 9, 20, 1.0),
    "acaiteria": (18, 40, 11, 23, 1.0),
    "farmacia": (40, 120, 7, 22, 0.9),
    "lanchonete": (25, 60, 17, 2, 0.9),
    "artesanato": (50, 200, 9, 18, 0.6),
    "papelaria": (20, 80, 8, 19, 0.6),
    "pet_shop": (60, 220, 8, 19, 0.7),
    "moveis_e_decoracao": (400, 1500, 9, 18, 0.5),
}
CIDADES = [
    ("Belém", "PA"), ("Castanhal", "PA"), ("Ananindeua", "PA"), ("Manaus", "AM"),
    ("São Luís", "MA"), ("Fortaleza", "CE"), ("Recife", "PE"), ("Salvador", "BA"),
    ("Belo Horizonte", "MG"), ("São Paulo", "SP"), ("Rio de Janeiro", "RJ"), ("Curitiba", "PR"),
]
NOMES_A = ["Flor", "Doce", "Bela", "Sol", "Cantinho", "Ponto", "Casa", "Estrela", "Raiz", "Encanto"]
NOMES_B = ["da Ana", "da Bia", "da Lu", "da Rosa", "da Jô", "da Ju", "da Mari", "da Cris", "da Dani", "da Lia"]

cats = list(CATEGORIAS)
pesos = np.array([CATEGORIAS[c][4] for c in cats])
pesos = pesos / pesos.sum()

lojistas = []
nomes_usados = set()
for i in range(N_LOJISTAS):
    cat = rng.choice(cats, p=pesos)
    tmin, tmax, abre, fecha, _ = CATEGORIAS[cat]
    cidade, uf = CIDADES[rng.integers(len(CIDADES))]
    while True:
        nome = f"{rng.choice(NOMES_A)} {rng.choice(NOMES_B)}"
        if nome not in nomes_usados:
            nomes_usados.add(nome)
            break
    lojistas.append({
        "id_lojista": 1001 + i,
        "nome_fantasia": nome,
        "categoria_loja": cat,
        "cidade": cidade,
        "uf": uf,
        "ticket_medio_loja": round(float(rng.uniform(tmin, tmax)), 2),
        "hora_abre": abre,
        "hora_fecha": fecha,
        "data_cadastro": (pd.Timestamp("2022-01-01")
                          + pd.Timedelta(days=int(rng.integers(0, 1500)))).date(),
    })
lojistas = pd.DataFrame(lojistas)


def hora_aberta(abre, fecha):
    # loja que fecha depois da meia-noite (ex.: lanchonete)
    if fecha > abre:
        return int(rng.integers(abre, fecha))
    horas = list(range(abre, 24)) + list(range(0, fecha))
    return int(rng.choice(horas))


def data_aleatoria(hora):
    dias = (FIM.normalize() - INICIO).days
    d = INICIO + pd.Timedelta(days=int(rng.integers(0, dias + 1)))
    return d + pd.Timedelta(hours=hora, minutes=int(rng.integers(0, 60)))


def novo_cartao():
    return f"C{rng.integers(10**7, 10**8)}"


BANDEIRAS = ["visa", "mastercard", "elo", "hipercard", "amex"]
P_BANDEIRA = [0.38, 0.38, 0.17, 0.04, 0.03]

# Clientes que já compraram na loja
clientes_loja = {lid: [novo_cartao() for _ in range(int(rng.integers(15, 60)))]
                 for lid in lojistas["id_lojista"]}

# Vendas normais
vendas = []
peso_loja = rng.uniform(0.4, 1.6, N_LOJISTAS)
peso_loja = peso_loja / peso_loja.sum()
for _ in range(N_VENDAS_NORMAIS):
    loja = lojistas.iloc[rng.choice(N_LOJISTAS, p=peso_loja)]
    ticket = loja["ticket_medio_loja"]
    valor = float(np.clip(rng.lognormal(np.log(ticket), 0.45), 3, ticket * 6))

    tipo = "credito" if rng.random() < (0.75 if ticket > 300 else 0.55) else "debito"
    if tipo == "debito":
        parcelas = 1
    elif ticket > 300:
        parcelas = int(rng.choice([1, 2, 3, 4, 5, 6, 10, 12], p=[.15, .1, .15, .1, .1, .2, .1, .1]))
    elif valor > 150:
        parcelas = int(rng.choice([1, 2, 3, 4], p=[.5, .25, .2, .05]))
    else:
        parcelas = 1

    modo = rng.choice(["aproximacao", "chip", "digitada"], p=[0.58, 0.39, 0.03])

    if rng.random() < 0.7:
        cartao, cliente_novo = rng.choice(clientes_loja[loja["id_lojista"]]), "nao"
    else:
        cartao, cliente_novo = novo_cartao(), "sim"

    vendas.append({
        "data_hora": data_aleatoria(hora_aberta(loja["hora_abre"], loja["hora_fecha"])),
        "id_lojista": loja["id_lojista"],
        "cartao": cartao,
        "bandeira": rng.choice(BANDEIRAS, p=P_BANDEIRA),
        "tipo_pagamento": tipo,
        "parcelas": parcelas,
        "modo_captura": modo,
        "valor": round(valor, 2),
        "cliente_novo": cliente_novo,
        "fraude": 0,
    })

# Vendas normais fora do padrão, pro modelo não acertar tudo
for _ in range(90):  # compra alta legítima
    loja = lojistas.sample(1, random_state=int(rng.integers(1e9))).iloc[0]
    vendas.append({
        "data_hora": data_aleatoria(hora_aberta(loja["hora_abre"], loja["hora_fecha"])),
        "id_lojista": loja["id_lojista"], "cartao": novo_cartao(),
        "bandeira": rng.choice(BANDEIRAS, p=P_BANDEIRA), "tipo_pagamento": "credito",
        "parcelas": int(rng.choice([3, 6, 10])), "modo_captura": rng.choice(["chip", "aproximacao", "digitada"], p=[.6, .3, .1]),
        "valor": round(float(loja["ticket_medio_loja"] * rng.uniform(3, 7)), 2),
        "cliente_novo": "sim", "fraude": 0,
    })
for _ in range(40):  # cliente que volta pra comprar mais um item
    base = vendas[int(rng.integers(len(vendas)))]
    for k in range(int(rng.integers(1, 3))):
        v = dict(base)
        v["data_hora"] = base["data_hora"] + pd.Timedelta(minutes=int(rng.integers(1, 8)) * (k + 1))
        v["valor"] = round(float(base["valor"] * rng.uniform(0.2, 0.8)), 2)
        vendas.append(v)

n_normais = len(vendas)

# Golpes
n_fraudes_alvo = int(round(n_normais * 0.042 / (1 - 0.042)))
n_a = int(n_fraudes_alvo * 0.45)
n_c = int(n_fraudes_alvo * 0.20)
n_b = n_fraudes_alvo - n_a - n_c

# Golpe A
for _ in range(n_a):
    loja = lojistas.iloc[int(rng.integers(N_LOJISTAS))]
    vendas.append({
        "data_hora": data_aleatoria(int(rng.choice([0, 1, 2, 3, 4, 5]))),
        "id_lojista": loja["id_lojista"], "cartao": novo_cartao(),
        "bandeira": rng.choice(BANDEIRAS, p=P_BANDEIRA), "tipo_pagamento": "credito",
        "parcelas": int(rng.choice([8, 10, 12])),
        "modo_captura": "digitada" if rng.random() < 0.85 else "chip",
        "valor": round(float(max(loja["ticket_medio_loja"] * rng.uniform(3, 8), rng.uniform(800, 3000))), 2),
        "cliente_novo": "sim", "fraude": 1,
    })

# Golpe B: 3 a 6 vendas seguidas do mesmo cartão
feitas = 0
while feitas < n_b:
    loja = lojistas.iloc[int(rng.integers(N_LOJISTAS))]
    cartao = novo_cartao()
    inicio = data_aleatoria(hora_aberta(loja["hora_abre"], loja["hora_fecha"]))
    qtd = min(int(rng.integers(3, 7)), n_b - feitas)
    t = inicio
    for _ in range(qtd):
        vendas.append({
            "data_hora": t, "id_lojista": loja["id_lojista"], "cartao": cartao,
            "bandeira": rng.choice(BANDEIRAS, p=P_BANDEIRA), "tipo_pagamento": "credito",
            "parcelas": 1,
            "modo_captura": rng.choice(["digitada", "aproximacao"], p=[0.7, 0.3]),
            "valor": round(float(rng.uniform(5, loja["ticket_medio_loja"] * 1.5)), 2),
            "cliente_novo": "sim", "fraude": 1,
        })
        t = t + pd.Timedelta(minutes=int(rng.integers(1, 4)))
    feitas += qtd

# Golpe C
for _ in range(n_c):
    loja = lojistas.iloc[int(rng.integers(N_LOJISTAS))]
    vendas.append({
        "data_hora": data_aleatoria(hora_aberta(loja["hora_abre"], loja["hora_fecha"])),
        "id_lojista": loja["id_lojista"], "cartao": novo_cartao(),
        "bandeira": rng.choice(BANDEIRAS, p=P_BANDEIRA), "tipo_pagamento": "credito",
        "parcelas": int(rng.choice([1, 2, 3, 6])),
        "modo_captura": rng.choice(["chip", "aproximacao", "digitada"], p=[0.5, 0.3, 0.2]),
        "valor": round(float(loja["ticket_medio_loja"] * rng.uniform(6, 14)), 2),
        "cliente_novo": "sim", "fraude": 1,
    })

df = pd.DataFrame(vendas)
df = df.merge(lojistas[["id_lojista", "categoria_loja", "cidade", "uf", "ticket_medio_loja"]],
              on="id_lojista", how="left")

# Vendas do mesmo cartão na mesma loja nos últimos 10 min (contando a atual)
df = df.sort_values(["cartao", "id_lojista", "data_hora"]).reset_index(drop=True)
contagem = np.ones(len(df), dtype=int)
for _, idx in df.groupby(["cartao", "id_lojista"]).groups.items():
    tempos = df.loc[idx, "data_hora"].values
    for j in range(len(idx)):
        janela = tempos[j] - np.timedelta64(10, "m")
        contagem[idx[j]] = int(((tempos[: j + 1] >= janela)).sum())
df["vendas_cartao_10min"] = contagem

df = df.sort_values("data_hora").reset_index(drop=True)
df.insert(0, "id_venda", np.arange(70001, 70001 + len(df)))
df["data_hora"] = df["data_hora"].dt.strftime("%Y-%m-%d %H:%M")

colunas = ["id_venda", "data_hora", "id_lojista", "categoria_loja", "cidade", "uf",
           "ticket_medio_loja", "cartao", "bandeira", "tipo_pagamento", "parcelas",
           "modo_captura", "valor", "cliente_novo", "vendas_cartao_10min", "fraude"]
df = df[colunas]

# Sujeira pra limpar no notebook
df = df.astype({"categoria_loja": "object", "modo_captura": "object", "valor": "float64"})
normais_idx = df.index[df["fraude"] == 0]

# grafia
sujos = rng.choice(normais_idx, 26, replace=False)
for k, i in enumerate(sujos):
    original = df.at[i, "modo_captura"]
    df.at[i, "modo_captura"] = [original.upper(), original.capitalize(), f" {original} ",
                                "aproximação" if original == "aproximacao" else original.upper()][k % 4]

# vazios
df.loc[rng.choice(normais_idx, 8, replace=False), "categoria_loja"] = np.nan
df.loc[rng.choice(normais_idx, 8, replace=False), "valor"] = np.nan

# valores impossíveis
df.loc[rng.choice(normais_idx, 2, replace=False), "parcelas"] = 0
df.loc[rng.choice(normais_idx, 1, replace=False), "parcelas"] = 36
df.loc[rng.choice(normais_idx, 2, replace=False), "valor"] = -abs(df["valor"].median())
df.loc[rng.choice(normais_idx, 2, replace=False), "vendas_cartao_10min"] = -1

# duplicadas
dups = df.loc[rng.choice(df.index, 7, replace=False)]
df = pd.concat([df, dups]).sort_values("data_hora", kind="stable").reset_index(drop=True)

df.to_csv("vendas_maquininha.csv", index=False)
lojistas.to_csv("lojistas.csv", index=False)
print("vendas:", df.shape, "| taxa de fraude:", round(df["fraude"].mean(), 4))
print("lojistas:", lojistas.shape)
