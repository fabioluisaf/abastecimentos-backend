# Changelog

## 1.0.0 (em desenvolvimento)
- Carros (`/carros`: listar, buscar, criar, atualizar e excluir), com nome, capacidade do tanque e a fração de álcool que havia no tanque antes do primeiro abastecimento. Excluir o carro exclui os abastecimentos dele.
- Abastecimentos de cada carro (`/carros/{carroId}/abastecimentos`: listar do mais novo para o mais antigo, criar, atualizar e excluir), com data, km total e preço por litro e litros de gasolina e de álcool.
- Tabela com a fração de álcool misturada à gasolina por data de vigência (migration V1): 27,5% desde 12/12/2023 e 32% desde 03/08/2026.
- Acesso pelo cabeçalho do Tailscale (`Tailscale-User-Login`), sem separar os dados por usuário. No perfil `dev` o usuário é fixo.
