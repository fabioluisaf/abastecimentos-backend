# Changelog

## 1.1.0
- Cada abastecimento traz a conta do álcool no tanque (`contaAlcool`): capacidade, fração anterior, litros que sobraram no tanque e o álcool deles, álcool abastecido, mistura da gasolina vigente na data e o álcool que veio na gasolina.

## 1.0.0
- Carros (`/carros`: listar, buscar, criar, atualizar e excluir), com nome, capacidade do tanque e a fração de álcool que havia no tanque antes do primeiro abastecimento. Excluir o carro exclui os abastecimentos dele.
- Abastecimentos de cada carro (`/carros/{carroId}/abastecimentos`: listar do mais novo para o mais antigo, criar, atualizar e excluir), com data, km total e preço por litro e litros de gasolina e de álcool.
- Cada abastecimento vem com os cálculos: litros, total pago, custo por litro, km desde o último, intervalo em dias, consumo (km/L e L/km), custo por km, litros de álcool no tanque e fração de álcool no tanque. O primeiro abastecimento do carro não tem os que dependem do anterior (vêm nulos).
- O álcool no tanque considera que todo abastecimento enche o tanque: fração anterior × (capacidade − litros abastecidos) + litros de álcool + litros de gasolina × mistura vigente na data.
- Tabela com a fração de álcool misturada à gasolina por data de vigência (migration V1): 27,5% desde 12/12/2023 e 32% desde 03/08/2026. Vale a da maior data que não passa da data do abastecimento; antes da primeira, vale a primeira.
- Acesso pelo cabeçalho do Tailscale (`Tailscale-User-Login`), sem separar os dados por usuário. No perfil `dev` o usuário é fixo.
