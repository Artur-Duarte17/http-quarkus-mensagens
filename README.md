# HTTP - Quarkus

## Objetivo

Este trabalho tem como objetivo implementar uma aplicacao REST simples em Quarkus para simular a troca de mensagens entre processos distribuidos usando HTTP.

A ideia central da atividade e relacionar a pratica com os conceitos estudados em Sistemas Distribuidos, principalmente passagem de mensagens, comunicacao cliente-servidor e o modelo request/reply.

## Tecnologias utilizadas

- Java 25
- Quarkus
- JAX-RS com RESTEasy
- Maven Wrapper
- Postman para testes manuais

## Estrutura da aplicacao

O codigo da aplicacao ficou dentro da pasta `quarkus-getting-started`, que foi a estrutura inicial gerada no projeto.

```text
http-quarkus-mensagens/
|-- README.md
`-- quarkus-getting-started/
    |-- pom.xml
    |-- src/
    |   |-- main/
    |   |   |-- java/
    |   |   |   `-- org/acme/
    |   |   |       |-- Mensagem.java
    |   |   |       |-- MensagemResource.java
    |   |   |       `-- MensagemStore.java
    |   |   `-- resources/
    |   |       `-- application.properties
    |   `-- test/
    |       `-- java/
    |           `-- org/acme/
    |               |-- MensagemResourceIT.java
    |               `-- MensagemResourceTest.java
    `-- mvnw.cmd
```

## Modelo de dados

A classe usada para representar a mensagem foi:

```java
public class Mensagem {
    public Long id;
    public String remetente;
    public String conteudo;
    public LocalDateTime timestamp;
}
```

## Endpoints

| Metodo | Rota | Descricao |
|---|---|---|
| GET | `/mensagens` | Retorna todas as mensagens armazenadas |
| GET | `/mensagens/{id}` | Retorna uma mensagem pelo id |
| POST | `/mensagens` | Cria uma nova mensagem |
| DELETE | `/mensagens/{id}` | Remove uma mensagem pelo id |

## Armazenamento

O armazenamento foi feito apenas em memoria, usando uma lista simples na classe `MensagemStore`.

Nao foi utilizado banco de dados, autenticacao, Docker ou qualquer arquitetura mais avancada, porque o foco da atividade e mostrar a comunicacao entre cliente e servidor usando HTTP.

## Arquitetura da solucao

Nesta atividade, o fluxo e simples:

1. O cliente envia uma requisicao HTTP.
2. O Quarkus recebe essa requisicao no endpoint REST.
3. A aplicacao processa a operacao pedida.
4. A resposta HTTP e devolvida ao cliente com o status adequado.

Seguindo a ideia estudada em aula, essa aplicacao representa uma comunicacao direta entre processos:

- Sender: cliente HTTP, como Postman ou navegador
- Receiver: aplicacao Quarkus
- Mensagem trafegada: requisicao HTTP contendo metodo, cabecalhos e, no caso do POST, o corpo JSON

O HTTP funciona sobre TCP. Na pratica, o cliente nao trabalha diretamente com sockets neste projeto, porque o Quarkus abstrai essa parte e disponibiliza uma forma mais simples de expor servicos REST. Isso se conecta com a ideia de middleware vista em aula: a aplicacao usa uma camada intermediaria que facilita a comunicacao distribuida.

## Fluxo do POST /mensagens

O fluxo do endpoint `POST /mensagens` acontece assim:

1. O cliente envia uma requisicao HTTP POST para `/mensagens`.
2. No corpo da requisicao vai um JSON com os dados da mensagem, por exemplo `remetente` e `conteudo`.
3. O Quarkus recebe essa requisicao e a classe `MensagemResource` chama a `MensagemStore`.
4. A `MensagemStore` cria um id manualmente, define o `timestamp` com a hora atual e guarda a mensagem na lista em memoria.
5. O servidor devolve a mensagem criada com status `201 Created`.

Exemplo de corpo enviado:

```json
{
  "remetente": "Postman",
  "conteudo": "Ola via HTTP"
}
```

## Relacao entre GET, POST, DELETE e send/receive

Relacionando com a teoria da disciplina:

- `POST /mensagens`: o cliente faz o envio de uma nova mensagem. Aqui o cliente faz o papel de sender e o servidor recebe e processa.
- `GET /mensagens` e `GET /mensagens/{id}`: o cliente envia uma requisicao pedindo dados e o servidor responde com a mensagem ou com a lista. Existe uma troca request/reply.
- `DELETE /mensagens/{id}`: o cliente envia uma solicitacao para remocao e o servidor responde confirmando a exclusao ou informando que o id nao existe.

Em todos os casos existe a logica de send/receive, porque um processo envia uma requisicao e outro processo recebe, interpreta e devolve uma resposta.

## Evidencias de funcionamento

Os testes abaixo foram realizados no Postman para validar o funcionamento dos endpoints pedidos no enunciado.

As capturas foram feitas em momentos diferentes da execucao da aplicacao. Por isso, os ids e os dados exibidos podem variar entre uma imagem e outra, mas os testes continuam validando corretamente os endpoints e os status HTTP esperados.

### 1. Consulta inicial de mensagens

Objetivo: verificar se o endpoint `GET /mensagens` esta ativo e retorna a lista em memoria.

Resultado observado: a aplicacao respondeu com `200 OK` e retornou uma lista vazia.

![GET /mensagens](docs/imagens/get-mensagens.png)

### 2. Envio de uma nova mensagem

Objetivo: cadastrar uma nova mensagem usando o endpoint `POST /mensagens`.

Resultado observado: a aplicacao respondeu com `201 Created` e devolveu o objeto criado com `id` e `timestamp`.

![POST /mensagens](docs/imagens/post-mensagem.png)

### 3. Busca de mensagem por id existente

Objetivo: consultar uma mensagem ja cadastrada usando `GET /mensagens/{id}`.

Resultado observado: a aplicacao respondeu com `200 OK` e retornou os dados da mensagem encontrada.

![GET /mensagens/{id}](docs/imagens/get-mensagem-id.png)

### 4. Busca de mensagem por id inexistente

Objetivo: verificar o comportamento do sistema quando o id informado nao existe.

Resultado observado: a aplicacao respondeu com `404 Not Found` e a mensagem `Mensagem nao encontrada`.

![GET /mensagens/99](docs/imagens/get-mensagem-id-erro.png)

### 5. Remocao de mensagem por id

Objetivo: remover uma mensagem ja cadastrada usando `DELETE /mensagens/{id}`.

Resultado observado: a aplicacao respondeu com `200 OK`, confirmando a remocao do recurso solicitado.

![DELETE /mensagens/1](docs/imagens/delete-mensagem.png)

## Explicacao dos status HTTP

- `200 OK`: usado quando a busca ou a remocao foi realizada com sucesso.
- `201 Created`: usado quando uma nova mensagem foi criada com sucesso no endpoint POST.
- `404 Not Found`: usado quando o cliente informa um id que nao existe na lista em memoria.

## Como executar o projeto

1. Abrir o terminal na pasta do projeto.
2. Entrar na pasta da aplicacao:

```powershell
cd .\quarkus-getting-started
```

3. Rodar a aplicacao em modo de desenvolvimento:

```powershell
.\mvnw.cmd quarkus:dev
```

4. A aplicacao ficara disponivel em:

```text
http://localhost:8080
```

## Como testar no Postman

### POST /mensagens

- Metodo: `POST`
- URL: `http://localhost:8080/mensagens`
- Body JSON:

```json
{
  "remetente": "Processo A",
  "conteudo": "Mensagem enviada via HTTP"
}
```

### GET /mensagens

- Metodo: `GET`
- URL: `http://localhost:8080/mensagens`

### GET /mensagens/{id}

- Metodo: `GET`
- URL: `http://localhost:8080/mensagens/1`

### DELETE /mensagens/{id}

- Metodo: `DELETE`
- URL: `http://localhost:8080/mensagens/1`

## Testes automatizados

Tambem foram criados testes automatizados para validar os endpoints principais:

- lista vazia com `GET /mensagens`
- criacao com `POST /mensagens`
- busca por id com `GET /mensagens/1`
- remocao com `DELETE /mensagens/1`
- retorno `404` para ids inexistentes

Para executar os testes:

```powershell
cd .\quarkus-getting-started
.\mvnw.cmd test
```
