# Sistema de Previsão Meteorológica Distribuído com gRPC e Spring Boot

Este projeto é um sistema cliente-servidor distribuído que fornece informações meteorológicas. O sistema foi desenvolvido utilizando Spring Boot e gRPC, onde a própria aplicação atua tanto como o servidor gRPC (disponibilizando os serviços de clima) quanto como o cliente (expondo uma API REST para que clientes comuns como o Postman possam consumir os dados).

## Como rodar o projeto

1. **Pré-requisitos**:
   - Java 17 ou superior instalado (o projeto utiliza Java 21)
   - Maven instalado (ou você pode utilizar o `mvnw` incluído no repositório)

2. **Compilando o projeto (Geração dos Stubs)**:
   Antes de rodar o projeto, é necessário compilar o arquivo `.proto` para gerar as classes Java (stubs).
   No terminal, na raiz do projeto, execute:
   ```bash
   ./mvnw clean compile
   ```
   Isso fará com que o plugin do `protobuf` leia o arquivo `weather.proto` e gere os arquivos do gRPC dentro de `target/generated-sources/`.

3. **Iniciando a Aplicação**:
   Execute o seguinte comando para iniciar o servidor:
   ```bash
   ./mvnw spring-boot:run
   ```
   A aplicação vai subir dois servidores internamente:
   - Servidor gRPC: rodando na porta **9090**
   - Servidor Tomcat (REST API): rodando na porta **8080**

4. **Testando via REST (Exemplos)**:
   - **Listar Cidades**: `GET http://localhost:8080/cidades`
   - **Obter Temperatura**: `GET http://localhost:8080/temperatura?cidade=Urutai`
   - **Cadastrar Cidade**: `POST http://localhost:8080/cidade`
     Corpo da requisição (JSON):
     ```json
     { "nome": "Goiania" }
     ```

## Explicação do Arquivo `.proto`

O arquivo `weather.proto` (localizado em `src/main/proto/`) é a espinha dorsal da comunicação do nosso sistema.

### Definição do Serviço (service)
```protobuf
service WeatherService {
    rpc ObterTemperaturaAtual (TemperaturaRequest) returns (TemperaturaResponse);
    rpc PrevisaoCincoDias (PrevisaoRequest) returns (PrevisaoResponse);
    rpc ListarCidades (Empty) returns (CidadesResponse);
    rpc CadastrarCidade (NovaCidadeRequest) returns (NovaCidadeResponse);
    rpc EstatisticasClimaticas (EstatisticasRequest) returns (EstatisticasResponse);
}
```
O `service WeatherService` define o contrato da nossa API gRPC. Ele especifica os métodos que o servidor disponibiliza e que os clientes podem chamar.

### Explicação de cada RPC implementado:
1. **`ObterTemperaturaAtual`**: Recebe o nome de uma cidade e retorna sua temperatura atual.
2. **`PrevisaoCincoDias`**: Recebe o nome da cidade e devolve uma lista com a previsão de temperatura para os próximos 5 dias.
3. **`ListarCidades`**: Recebe uma mensagem vazia e retorna uma lista com o nome de todas as cidades disponíveis no servidor.
4. **`CadastrarCidade`**: Recebe o nome de uma nova cidade, cria internamente as simulações meteorológicas e retorna uma mensagem de sucesso.
5. **`EstatisticasClimaticas`**: Calcula e retorna os valores da média, mínima e máxima das temperaturas previstas de uma cidade requisitada.

### Definição das Mensagens (message)
As mensagens são as estruturas de dados trocadas na requisição (Request) e na resposta (Response).
Exemplo:
```protobuf
message TemperaturaRequest {
    string cidade = 1;
}
message TemperaturaResponse {
    float temperatura = 1;
}
```
Essas mensagens indicam que, para pedir a temperatura (`TemperaturaRequest`), o cliente envia uma `string` (nome da cidade). E a resposta (`TemperaturaResponse`) conterá um `float` correspondente à temperatura. O número `= 1` não é o valor, mas sim o identificador/posição do campo na serialização binária do protobuf.

### Como o `.proto` gera código (stubs)
Ao utilizarmos o plugin `protobuf-maven-plugin` no `pom.xml`, o processo de build do Maven invoca o compilador do Protobuf (`protoc`). Esse compilador traduz a sintaxe neutra do arquivo `.proto` em classes Java reais.
1. O plugin gera as classes de Message (como `TemperaturaRequest.java`) usando o padrão Builder.
2. Gera as interfaces e stubs para o serviço gRPC (`WeatherServiceGrpc.java`). O **Stub** atua como um representante local no cliente, escondendo a complexidade da rede e serialização durante a comunicação.

## Explicando o Fluxo Completo (Requisição HTTP → Chamada gRPC)

O fluxo da nossa aplicação se dá em duas etapas (Ponte REST -> gRPC):
1. **Cliente HTTP (ex: Postman) faz a requisição**:
   O usuário envia uma requisição REST. Por exemplo: `GET http://localhost:8080/temperatura?cidade=Urutai`.
2. **O Controller Spring Boot (REST) recebe o request**:
   O `WeatherRestController` mapeado na rota captura esse request e o parâmetro da URL.
3. **Conversão REST para gRPC**:
   Dentro do Controller, nós utilizamos os stubs gerados (`WeatherServiceBlockingStub`) e transformamos os dados da web (`String cidade`) em um objeto do gRPC via Builder:
   `TemperaturaRequest request = TemperaturaRequest.newBuilder().setCidade(cidade).build();`
4. **Chamada RPC**:
   O Controller então chama o método do stub: `weatherServiceStub.obterTemperaturaAtual(request)`. O stub serializa o request usando protobuf e envia os bytes (via HTTP/2) para o Servidor gRPC local (porta 9090).
5. **Processamento pelo Servidor gRPC**:
   A classe `WeatherGrpcService` recebe a requisição binária, desserializa, busca os dados da cidade internamente no seu map de simulações, monta um `TemperaturaResponse` e retorna o dado pelo stream.
6. **Resposta HTTP final**:
   O Client (Controller REST) recebe o response do stub gRPC, extrai o valor do `float`, converte de volta para o formato desejado (ex: String e JSON) e o Spring retorna como resposta para a requisição HTTP original do Postman.

## Print da Tela do Sistema Funcionando

> ![img.png](img.png)![img_1.png](img_1.png)![img_2.png](img_2.png)![img_3.png](img_3.png)![img_4.png](img_4.png)
