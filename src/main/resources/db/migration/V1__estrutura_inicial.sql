CREATE TABLE carros (
    id UUID PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    capacidade_tanque NUMERIC(6, 3) NOT NULL,
    alcool_inicial NUMERIC(5, 4) NOT NULL,
    CONSTRAINT ck_carros_capacidade_tanque CHECK (capacidade_tanque > 0),
    CONSTRAINT ck_carros_alcool_inicial CHECK (alcool_inicial BETWEEN 0 AND 1)
);

CREATE TABLE abastecimentos (
    id UUID PRIMARY KEY,
    carro_id UUID NOT NULL,
    data DATE NOT NULL,
    km_total INTEGER NOT NULL,
    preco_gasolina NUMERIC(6, 3) NOT NULL,
    litros_gasolina NUMERIC(6, 3) NOT NULL,
    preco_alcool NUMERIC(6, 3) NOT NULL,
    litros_alcool NUMERIC(6, 3) NOT NULL,
    CONSTRAINT fk_abastecimentos_carro FOREIGN KEY (carro_id) REFERENCES carros (id) ON DELETE CASCADE,
    CONSTRAINT uq_abastecimentos_carro_km UNIQUE (carro_id, km_total),
    CONSTRAINT ck_abastecimentos_km_total CHECK (km_total > 0),
    CONSTRAINT ck_abastecimentos_gasolina CHECK (preco_gasolina >= 0 AND litros_gasolina >= 0),
    CONSTRAINT ck_abastecimentos_alcool CHECK (preco_alcool >= 0 AND litros_alcool >= 0),
    CONSTRAINT ck_abastecimentos_litros CHECK (litros_gasolina + litros_alcool > 0)
);

CREATE INDEX idx_abastecimentos_carro_data ON abastecimentos (carro_id, data);

CREATE TABLE misturas_gasolina (
    vigente_desde DATE PRIMARY KEY,
    fracao_alcool NUMERIC(4, 3) NOT NULL,
    CONSTRAINT ck_misturas_gasolina_fracao_alcool CHECK (fracao_alcool BETWEEN 0 AND 1)
);

INSERT INTO misturas_gasolina (vigente_desde, fracao_alcool) VALUES
    ('2023-12-12', 0.275),
    ('2026-08-03', 0.320);
