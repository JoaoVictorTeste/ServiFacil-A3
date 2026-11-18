<div align="center">

# 🛠️ ServiFácil

### Plataforma desktop que conecta clientes a profissionais autônomos da sua região

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20testes-yellow)

<br>

**Cliente:**

<img width="1918" height="1028" alt="Tela do ServiFácil" src="https://github.com/user-attachments/assets/53e78aac-1ade-45e8-b88f-cc7424e17cd4" />

</div>
---

<br>

**Profissional:**

<img width="1920" height="1026" alt="image" src="https://github.com/user-attachments/assets/dfa333c2-a0a3-4f9a-bd0d-5a4924064550" />


</div>
---

## 📖 Sobre

O **ServiFácil** aproxima quem precisa de um serviço (pintura, elétrica, reparos e mais) de profissionais autônomos da própria região. O cliente pede, recebe orçamentos, conversa pelo chat e escolhe o melhor. O pagamento fica retido e só é liberado quando o serviço é concluído. No fim, o cliente avalia o profissional.

Os dados ficam em um servidor central, então vários usuários, em computadores diferentes, usam o sistema ao mesmo tempo.

## ✨ Funcionalidades

- Cadastro, login e perfil de clientes e profissionais
- Solicitações com fotos, prazo e urgência
- Orçamentos, comparação e aceite
- Chat e notificações
- Pagamento retido, com disputa e reembolso
- Avaliações, favoritos e carteira do profissional

## 🧰 Tecnologias

Java 17 · Swing e Java 2D · PostgreSQL · JDBC (DAO) · HikariCP · Maven · Tailscale · API ViaCEP

## 🚀 Como rodar

1. Crie o banco no PostgreSQL:
   ```sql
   CREATE USER servifacil_user WITH PASSWORD 'sua_senha';
   CREATE DATABASE servifacil OWNER servifacil_user;
   ```
2. Crie um `config.properties` na pasta do app:
   ```properties
   host=localhost
   porta=5432
   banco=servifacil
   usuario=servifacil_user
   senha=sua_senha
   ```
3. Gere o executável: `mvn package`
4. Rode: `java -jar target/ServiFacil.jar` (com o `config.properties` na pasta onde você executa)

> Para usar em vários computadores, o `host` passa a ser o IP do servidor (por exemplo, o IP da VPN Tailscale).

## 👥 Autores

- **Integrante 1** - [@JoaoVictorTeste](https://github.com/JoaoVictorTeste)
- **Integrante 2** - [@FelipePedrasMalaquias](https://github.com/FelipePedrasMalaquias)
- **Integrante 3** - [@Bernardomachadoc](https://github.com/Bernardomachadoc)
- **Integrante 4** - [@usuario4](https://github.com/usuario4)
- **Integrante 5** - [@usuario5](https://github.com/usuario5)
