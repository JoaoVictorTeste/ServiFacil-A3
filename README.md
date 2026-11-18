<div align="center">

# 🛠️ ServiFácil

### Plataforma desktop que conecta clientes a profissionais autônomos da sua região

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing%20%2B%20Java%202D-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20testes-yellow)

<br>

![Tela do ServiFácil](docs/screenshot.png)

</div>

---

## 📖 Sobre o projeto

O **ServiFácil** aproxima quem precisa de um serviço (pintura, elétrica, reparos e muito mais) de profissionais autônomos da própria região.

O cliente descreve o que precisa, com título, prazo, fotos e urgência, e recebe **orçamentos** de profissionais compatíveis. Depois é só comparar, conversar pelo chat e escolher. O **pagamento fica retido** e só é liberado quando o serviço é concluído, o que protege os dois lados. No fim, o cliente **avalia** o profissional, que vai construindo sua reputação.

Todos os dados ficam em um **servidor central**, então vários usuários, em computadores diferentes, usam o sistema ao mesmo tempo.

## ✨ Funcionalidades

**Para o cliente**
- Cadastro, login e perfil com endereço preenchido automaticamente pelo CEP
- Criação de solicitações com fotos, prazo, urgência e profissional de preferência
- Comparação de orçamentos (mão de obra, material e taxas) e aceite do melhor
- Chat com o profissional, notificações e histórico em *Meus serviços*
- Pagamento retido, com opção de disputa e reembolso
- Avaliação do profissional e lista de favoritos

**Para o profissional**
- Perfil com profissão, localização, contatos, disponibilidade, foto e portfólio
- Recebe só as solicitações compatíveis com sua profissão, gênero e região
- Envio de orçamentos, com taxas para urgência e fim de semana
- Conclusão do serviço por **códigos de início e fim** ou por **fotos do trabalho pronto**
- Carteira com saldo, saques e movimentações
- Nota média e avaliações dos clientes

## 🧰 Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Interface | Swing, AWT e Java 2D (componentes personalizados) |
| Banco de dados | PostgreSQL 18 |
| Acesso a dados | JDBC, padrão DAO e HikariCP (pool de conexões) |
| Build | Maven (plugin Shade, gera um único `.jar`) |
| Rede | Tailscale (VPN) para acessar o servidor de qualquer lugar |
| Serviços externos | API ViaCEP |

## 🏗️ Como funciona

O aplicativo roda em cada computador, e o único ponto central é o banco de dados, que também guarda as fotos.

```mermaid
flowchart LR
    A["💻 PC do cliente<br/>ServiFacil.jar"] -- "Tailscale (VPN)" --> S
    B["💻 PC do profissional<br/>ServiFacil.jar"] -- "Tailscale (VPN)" --> S
    S[("🗄️ Servidor<br/>PostgreSQL")]
```

As telas se atualizam sozinhas: quando um usuário grava algo (um orçamento, uma mensagem), o app dos outros percebe a mudança e recarrega os dados.

## 🚀 Como rodar

### Pré-requisitos
- [JDK 17 ou superior](https://adoptium.net)
- [Maven](https://maven.apache.org) (ou o Maven do IntelliJ IDEA)
- [PostgreSQL](https://www.postgresql.org/download/)

### 1. Preparar o banco
Com o PostgreSQL instalado, crie o usuário e o banco (troque a senha):

```sql
CREATE USER servifacil_user WITH PASSWORD 'sua_senha_aqui';
CREATE DATABASE servifacil OWNER servifacil_user;
```

As tabelas são criadas automaticamente na primeira execução.

### 2. Configurar a conexão
Crie um arquivo `config.properties` na mesma pasta de onde o app será executado:

```properties
host=localhost
porta=5432
banco=servifacil
usuario=servifacil_user
senha=sua_senha_aqui
```

> ⚠️ **Não envie esse arquivo para o GitHub**, pois ele contém a senha do banco. Adicione `config.properties` ao seu `.gitignore`.

### 3. Gerar o executável
```bash
mvn package
```
O arquivo `target/ServiFacil.jar` será gerado.

### 4. Executar
Na pasta onde estão o `ServiFacil.jar` e o `config.properties`:

```bash
java -jar ServiFacil.jar
```

No Windows, também dá para usar o `ServiFacil.bat`.

> Na primeira execução são criadas contas de demonstração (`joao@demo.com` e `profissional@demo.com`, senha `123456`), úteis apenas para testes.

## 🌐 Usando em vários computadores

1. Instale o PostgreSQL em um computador que ficará ligado (o **servidor**).
2. No `postgresql.conf`, use `listen_addresses = '*'`. No `pg_hba.conf`, libere o acesso do usuário ao banco para a sua rede, por exemplo:
   ```
   host    servifacil    servifacil_user    100.64.0.0/10    scram-sha-256
   ```
3. Libere a porta **5432** no firewall do servidor e reinicie o serviço do PostgreSQL.
4. Instale o [Tailscale](https://tailscale.com) no servidor e nos outros computadores, com a mesma conta, e anote o IP `100.x.x.x` do servidor.
5. Em cada computador, copie o `ServiFacil.jar` e crie um `config.properties` com `host=100.x.x.x` (o IP do servidor).

## 📁 Estrutura do projeto

```
ServiFacil/
├── src/
│   ├── ServiFacilApp.java     # Interface e fluxo principal do app
│   ├── DatabaseHelper.java    # Conexão com o PostgreSQL (pool HikariCP)
│   ├── ArquivosDB.java        # Fotos guardadas no banco, com cache local
│   ├── PerfilDAO.java         # Perfis, portfólio e favoritos
│   ├── SolicitacaoDAO.java    # Solicitações, orçamentos, chat e avaliações
│   ├── PagamentoDAO.java      # Pagamentos, disputas e carteira
│   ├── Componentes.java       # Componentes visuais personalizados
│   ├── Tema.java              # Cores e estilo
│   ├── SenhaUtil.java         # Hash de senhas
│   └── ViaCep.java            # Consulta de endereço pelo CEP
├── ServiFacil/
│   └── ServiFacil.bat         # Atalho para abrir o app no Windows
└── pom.xml
```

## 📌 Estado atual e próximos passos

O projeto é um **protótipo funcional em fase de testes**, já usado em computadores de redes diferentes.

- [x] Cadastro, perfis, solicitações e orçamentos
- [x] Chat e notificações
- [x] Pagamento retido, disputa e carteira
- [x] Avaliações e favoritos
- [x] Dados e fotos compartilhados entre vários computadores
- [ ] Hospedar o banco em um servidor na nuvem, ligado 24 horas
- [ ] Criar uma API entre o app e o banco, para a senha do banco não ficar em cada computador
- [ ] Integrar um meio de pagamento real
- [ ] Testes com mais usuários

## 👥 Autores

- **Seu nome** - [@seu-usuario](https://github.com/seu-usuario)
- **Nome do colega** - [@usuario-do-colega](https://github.com/usuario-do-colega)

---

<div align="center">
Feito com ☕ e Java
</div>
