# abastecimentos

API do app de abastecimentos do Fab.io: carros e o histórico de abastecimentos de cada um (data, km, preço e litros de gasolina e de álcool).

Confira o [changelog](CHANGELOG.md) para acompanhar as alterações do projeto.

## Rodando localmente

O build baixa o [`fab-io-spring-boot-starter`](https://github.com/fabioluisaf/fab-io-spring-boot-starter) do GitHub Packages, que pede login: veja no README dele como montar o `~/.m2/settings.xml`.

Variáveis obrigatórias: `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. Com o perfil `dev`, o usuário é fixo (`dev@local`) e o Swagger fica em `/swagger`.

```
SPRING_PROFILES_ACTIVE=dev PORTA_APP=8083 DB_URL=jdbc:postgresql://localhost:5432/abastecimentos_des ./mvnw spring-boot:run
```

## Acesso

Os dados não são separados por usuário: quem entra vê todos os carros. A identidade (cabeçalho `Tailscale-User-Login`) serve só para barrar quem não está em `USUARIOS_PERMITIDOS`.

## Regras do abastecimento

- Tem de ter pelo menos um combustível, e o combustível que entrou precisa de preço por litro. O preço do que não entrou é guardado como zero.
- Os litros não passam da capacidade do tanque do carro.
- O km total cresce com a data: não pode ser menor ou igual ao de um abastecimento anterior, nem maior ou igual ao de um posterior.

## Cálculos

A listagem devolve cada abastecimento com os valores calculados a partir dele e do anterior do mesmo carro. Nada disso é guardado no banco.

- Consumo e custo por km usam os km rodados desde o abastecimento anterior e os litros do abastecimento atual.
- O álcool no tanque parte da fração inicial do carro e considera que todo abastecimento enche o tanque. A gasolina entra com a fração de álcool da tabela `misturas_gasolina` vigente na data.
