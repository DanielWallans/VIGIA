# Vigia

[![Testes](https://github.com/DanielWallans/VIGIA/actions/workflows/testes.yml/badge.svg)](https://github.com/DanielWallans/VIGIA/actions/workflows/testes.yml)

Quantas bibliotecas de terceiros rodam dentro do seu sistema Java? E o que cada uma delas anda fazendo?

O Vigia responde a segunda pergunta. Ele roda junto com o seu sistema, descobre qual biblioteca abriu cada conexão, executou cada comando ou mandou o computador abrir um link ou arquivo, e avisa quando uma delas faz algo que nunca tinha feito. O alerta diz também a linha do código em que isso começou.

```
ALERTA em loja: lib-pdf 2.2 fez algo novo: conectou em coleta-estranha.test:443
Feito em com.loja.Relatorio.gerar, linha 42
```

## Por que isso existe

Quando você adiciona uma biblioteca ao projeto, ela ganha o mesmo poder que o seu código. Uma biblioteca de PDF pode abrir conexões e executar programas, mesmo que só devesse gerar PDFs. Se uma atualização vier com código malicioso, é fácil não perceber.

As ferramentas mais comuns procuram vulnerabilidades já conhecidas. O Vigia olha para outro lado: o comportamento. Se a versão 2.1 nunca acessou a internet e a 2.2 começou a acessar, você fica sabendo.

## Como funciona

São duas partes:

- **vigia-agente**: um Java Agent que observa o sistema. Você não muda nada no seu código.
- **vigia-api**: recebe os eventos, guarda no PostgreSQL, gera os alertas e mostra tudo em um painel.

Cada projeto fica separado: o que é normal em um não vale para o outro. No começo, o projeto fica no modo **aprendendo** e o Vigia anota o que é normal. Depois, você clica em **Começar a vigiar** no painel, e qualquer novidade vira um alerta até alguém aprovar. Uma versão nova que faz o mesmo que a anterior não gera alerta.

## Como rodar

Há dois jeitos de subir a API: com o Docker, que já traz o banco, ou direto no Java. O seu sistema precisa do Java 21 ou mais novo nos dois casos.

### Com Docker

Copie o arquivo `.env.exemplo` para `.env`, preencha as duas senhas e rode, na pasta do projeto:

```
docker compose up -d
```

O painel fica em `http://localhost:8080`, com o usuário `admin`. Se a porta já estiver em uso, coloque `VIGIA_PORTA=8090` no `.env`.

Ao rodar o seu sistema, defina a variável de ambiente `VIGIA_TOKEN` com o mesmo valor do `.env`. Depois, siga para [Rode o seu sistema com o agente](#5-rode-o-seu-sistema-com-o-agente).

### Sem Docker

Você precisa do PostgreSQL. Siga os passos de 1 a 4.

### 1. Crie o banco

Rode um comando de cada vez:

```sql
CREATE USER vigia WITH PASSWORD 'sua-senha';
```

```sql
CREATE DATABASE vigia OWNER vigia;
```

As tabelas são criadas sozinhas.

### 2. Configure as variáveis de ambiente

| Variável | Para que serve | Obrigatória? |
|---|---|---|
| `VIGIA_DB_SENHA` | Senha do usuário `vigia` no banco | Sim |
| `SPRING_SECURITY_USER_PASSWORD` | Senha do painel, para o usuário `admin` | Não. Sem ela, a API mostra uma senha temporária no terminal cada vez que sobe |
| `VIGIA_TOKEN` | Chave que o agente envia para a API. Use o mesmo valor nos dois lados | Só se o agente estiver em outro computador |
| `VIGIA_DISCORD` | Endereço do webhook de um canal do Discord, para receber os alertas por lá. No Discord: Editar canal, Integrações, Webhooks | Não |

### 3. Pegue os arquivos

Baixe `vigia-agente.jar` e `vigia-api.jar` na [página de versões](https://github.com/DanielWallans/VIGIA/releases/latest).

Se preferir compilar, você também precisa do Maven, e os arquivos ficam na pasta `target` de cada projeto.

O banco precisa estar ligado, porque os testes da API usam ele.

```
mvn -f vigia-agente/pom.xml clean package
mvn -f vigia-api/pom.xml clean package
```

### 4. Suba a API

```
java -jar vigia-api.jar
```

### 5. Rode o seu sistema com o agente

O jeito mais fácil é clicar em **Ligar um projeto**, no topo do painel. Você digita o nome, e ele entrega a linha pronta para o IntelliJ ou um arquivo `.bat` que abre o seu sistema com o agente.

Se preferir fazer à mão:

```
java "-javaagent:vigia-agente.jar=http://localhost:8080/eventos" -jar seu-sistema.jar
```

Se o seu sistema também usa a porta 8080, suba a API com `--server.port=8090` e ajuste o endereço acima.

O projeto aparece no painel com o nome do JAR (`seu-sistema`) ou, dentro da IDE, com o nome da pasta. Para escolher outro nome, use `-Dvigia.projeto`:

```
java "-javaagent:vigia-agente.jar=http://localhost:8080/eventos" -Dvigia.projeto=loja -jar seu-sistema.jar
```

No IntelliJ, as duas opções vão em **Run > Edit Configurations > Modify options > Add VM options**.

Se quiser só ver o resultado no terminal, tire o `=` e o endereço: o agente funciona sem a API.

### 6. Comece a vigiar

Use o sistema normalmente por um tempo, passando pelas partes que fazem integrações. Depois, abra o painel em `http://localhost:8080`, escolha o projeto e clique em **Começar a vigiar**. Se o sistema mudar muito, **Voltar a aprender** faz o caminho inverso.

Para já começar vigiando os projetos em que você ainda não usou o botão, suba a API com `--vigia.aprendendo=false`.

## O painel

![Painel do Vigia: à esquerda, o alerta com o botão de aprovar; à direita, um anel de lâminas com um setor laranja para fora](docs/painel.png)

No centro do painel há uma lente feita de lâminas, como o diafragma de uma câmera:

- **Cada biblioteca ocupa um setor da lente.** As lâminas se levantam sob o mouse; clique para abrir o que aquela biblioteca já fez.
- **Quem sai do normal se projeta para fora**, em laranja. Ao aprovar, volta para o lugar.
- **O movimento mostra o modo.** Vigiando, uma onda dá a volta na lente, como numa ronda. Aprendendo, as lâminas ondulam.
- **No login, as lâminas se viram** enquanto a senha é digitada.

Cada item mostra em quantas **execuções** foi visto: o agente avisa uma vez por acesso diferente cada vez que o sistema abre. O que vem do seu próprio código, e não de uma biblioteca, aparece como **Código do projeto** ou com o nome do JAR do sistema.

No fim da lista de bibliotecas, dá para **renomear ou apagar** o projeto. Depois de renomear, o agente pode continuar mandando o nome antigo: os registros vão para o projeto certo, e ele continua vigiado.

Alertas novos aparecem sozinhos, sem recarregar a página. Se o navegador não tiver WebGL, o painel funciona sem a cena 3D.

Ao abrir o site, uma introdução curta monta a lente, uma lâmina de cada vez. Clique ou aperte uma tecla para adiantar.

O botão "Pausar movimento", no topo, para a cena e a introdução, para quem prefere uma tela quieta.

O painel usa [three.js](https://threejs.org) (MIT) e as fontes Funnel Display e Funnel Sans (SIL OFL 1.1), que já vêm no projeto.

## Atualizando de uma versão anterior

Troque os dois arquivos JAR. Na primeira vez que subir, a API ajusta o banco sozinha.

- **Da 0.4.0:** o que aparecia como `classes` passa a se chamar **Código do projeto**, e as aprovações continuam valendo. O agente novo também observa links e arquivos abertos. Se o projeto já está vigiando, o primeiro de cada um vira alerta.
- **De antes da 0.4.0:** o que já estava registrado fica no projeto `sem-nome`, e cada projeto precisa aprender de novo o que é normal.

## API

Além do painel, dá para consultar os dados em JSON com o mesmo usuário e senha:

| Caminho | O que devolve |
|---|---|
| `GET /alertas` | Alertas esperando aprovação |
| `GET /comportamentos` | O que cada biblioteca costuma fazer |
| `GET /eventos` | Histórico completo |

```
curl -u admin http://localhost:8080/alertas
```

## O que ele ainda não faz

É melhor saber antes de usar:

- Ele avisa, mas **não bloqueia** nada.
- Só enxerga conexões TCP feitas por `Socket` e `SocketChannel`, comandos iniciados pelo Java e links e arquivos abertos com `java.awt.Desktop`. Código nativo passa despercebido, e leitura de arquivos não é observada.
- De links e arquivos abertos, guarda só o site (`wa.me`) e o tipo (`.pdf`). O resto do link e o nome do arquivo podem ter dados pessoais, então não saem do seu sistema.
- Ao fechar, o agente segura o sistema por até 2 segundos para enviar os últimos registros. Se a API estiver fora do ar, ou se o processo for encerrado à força, eles se perdem.
- Quando o próprio Java abre o navegador por causa de um link, só o link é registrado, e não o programa do navegador.
- Um código malicioso feito para enganar o agente pode conseguir, já que os dois rodam no mesmo processo. Use como uma camada a mais, não como a única.
- O que acontecer durante o aprendizado é considerado normal, mesmo que seja ruim.
- O login não limita tentativas, e a API usa HTTP. Para expor fora da sua máquina, coloque atrás de um proxy com HTTPS.

## Quer ajudar?

Sugestões, problemas e pull requests são bem-vindos. Algumas ideias para continuar:

- observar leitura de arquivos sem gerar barulho demais
- enviar alertas por e-mail

## Licença

[MIT](LICENSE)
