# Vigia

Descubra qual biblioteca do seu sistema Java está acessando a rede e receba um alerta quando uma delas fizer algo novo.

```
ALERTA: spring-web 7.2.0 fez algo novo: CONEXAO em site-estranho.test:443
```

## O problema

Um projeto Java usa dezenas de bibliotecas de terceiros, e todas têm o mesmo poder que o seu código. Se uma atualização trouxer código malicioso, ela pode enviar dados para fora sem ninguém perceber.

O Vigia observa o sistema em execução, aprende o que é normal para cada biblioteca e avisa quando o comportamento muda. Não é preciso alterar o código do sistema observado.

## Como funciona

| Parte | O que faz |
|---|---|
| `vigia-agente` | Java Agent que roda junto com o sistema, detecta as conexões e descobre de qual JAR elas vieram |
| `vigia-api` | API em Spring Boot que guarda os eventos no PostgreSQL e gera os alertas |

A API trabalha em dois modos:

- **Aprendendo** (padrão): tudo o que acontece é memorizado como normal.
- **Vigiando**: qualquer comportamento novo vira um alerta, até ser aprovado. Uma versão nova que faz o mesmo que a anterior não gera alerta.

## Como rodar

Você precisa de JDK 21 ou superior, Maven e PostgreSQL.

### 1. Crie o banco

Execute um comando por vez:

```sql
CREATE USER vigia WITH PASSWORD 'sua-senha';
```

```sql
CREATE DATABASE vigia OWNER vigia;
```

Guarde a senha na variável de ambiente `VIGIA_DB_SENHA`. As tabelas são criadas automaticamente.

### 2. Compile

Os testes da API usam o banco, então ele precisa estar ligado.

```
mvn -f vigia-agente/pom.xml clean package
mvn -f vigia-api/pom.xml clean package
```

### 3. Suba a API

```
java -jar vigia-api/target/vigia-api-0.0.1-SNAPSHOT.jar
```

### 4. Rode o seu sistema com o agente

```
java "-javaagent:vigia-agente/target/vigia-agente.jar=http://localhost:8080/eventos" -jar seu-sistema.jar
```

Sem o endereço depois do `=`, o agente apenas mostra as conexões no terminal.

Se o seu sistema também usa a porta 8080, suba a API em outra com `--server.port=8090` e ajuste o endereço do agente.

### 5. Comece a vigiar

Depois de usar o sistema por um tempo no modo de aprendizado, reinicie a API assim:

```
java -jar vigia-api/target/vigia-api-0.0.1-SNAPSHOT.jar --vigia.aprendendo=false
```

### 6. Acompanhe pelo painel

Abra `http://localhost:8080` no navegador para ver o modo atual, aprovar alertas e consultar o que cada biblioteca costuma fazer.

## Endereços da API

| Método | Caminho | Descrição |
|---|---|---|
| `GET` | `/` | Painel no navegador |
| `GET` | `/alertas` | Alertas pendentes |
| `POST` | `/alertas/{id}/aprovar` | Marca um alerta como comportamento normal |
| `GET` | `/comportamentos` | O que cada biblioteca costuma fazer |
| `GET` | `/eventos` | Histórico completo |
| `POST` | `/eventos` | Usado pelo agente para enviar eventos |
| `GET` | `/teste-conexao` | Faz uma conexão com `example.com`, para testar o agente |

## Limitações

O projeto está em desenvolvimento e ainda não deve ser usado em produção.

- A API não tem login: quem tiver acesso a ela pode aprovar alertas.
- O agente detecta e avisa, mas não bloqueia conexões.
- Só conexões TCP feitas por `Socket` e `SocketChannel` são detectadas. Código nativo passa despercebido.
- A conexão é atribuída ao JAR mais próximo na pilha de chamadas. Se uma biblioteca usar o Spring para se conectar, aparecerá o Spring.
- O que acontecer durante o aprendizado é considerado normal, mesmo que seja malicioso.

## Próximos passos

- [ ] Login na API
- [ ] Mostrar a cadeia de bibliotecas de cada conexão
- [ ] Detectar leitura de arquivos e execução de comandos

## Licença

[MIT](LICENSE)
