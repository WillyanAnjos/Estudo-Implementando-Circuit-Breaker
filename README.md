
Este projeto é voltado para estudos sobre Circuit Breaker utilizando Java/Spring, MongoDB, Redis e Resilience4j

O padrão foi aplicado na classe de comentários, já que ela faz requisições para um serviço externo, então caso haja falhas seguidas nas requisições, o Circuit Breaker entra em ação, atualmente colocando um fallback para no response, puxar a lista de comentários armazenados no Redis.

Entendimento sobre:

O padrão Circuit breaker ajuda a evitar a ocorrência de múltiplas falhas em cascata, ou seja permite construir um serviço tolerante a falhas e resiliente que consiga sobreviver quando os serviços que ele consome estiverem off ou com muita latência.


Estados do Circuit Breaker

Closed = Quando tudo ta normal, o Circuit permanece Closed e todas as chamadas para os serviços ocorrem normalmente.
Porém, se o número de falhas excede um limite predeterminado, o estado muda para Open

Open = Neste estado, o Circuit breaker não executará a chamada do serviço e retornará um erro tratado

Half-Open = Depois de um tempo, o estado é alterado para Half-Open para verificar se o problema original ainda ocorre. Se a falha continuar, ele volta para Open, se for resolvido, ele volta para Closed



Foi utilizado a ferramenta Wiremock para mocar o serviço de comentário, utilizando o seguinte json:
{
   "request":{
      "method":"GET",
      "url":"/comments/6a77f472d9c0e4347345115f"
   },
   "response":{
      "status":200,
      "headers":{
         "Content-Type":"application/json"
      },
      "jsonBody":[
         {
            "author":"Willyan Anjos",
            "text":"Testando um comentário"
         }
      ]
   }
}

Atualmente o está configurado para, em uma janela de 8 tentativas, a quantidade mínima de falhas é 4, depois disso ele muda o estado do Circuit Breaker para Open, criando assim o fallback, logo depois de 60 segundos que é o tempo padrão, ele volta para Half-Open para validar se continuar dando erros, se não, ele muda o estado para Closed e o fluxo segue normal.

Request de exemplo

GET http://localhost:8080/api/v1/publications/
{
	"id": "6a77f472d9c0e4347345115f",
	"title": "Dev de olho",
	"imageUrl": "http://localhost:8080/image.png",
	"text": "Onde você encontra",
	"comments": [
		{
			"author": "cxbxc",
			"text": "sends"
		}
	]
}

GET http://localhost:8080/api/v1/publications/6a77f472d9c0e4347345115f
{
	"id": "6a77f472d9c0e4347345115f",
	"title": "Dev de olho",
	"imageUrl": "http://localhost:8080/image.png",
	"text": "Onde você encontra",
	"comments": [
		{
			"author": "cxbxc",
			"text": "sends"
		}
	]
}

POST http://localhost:8080/api/v1/publications
{
  "title": "Dev de olho",
  "imageUrl": "http://localhost:8080/image.png",
  "text": "Onde você encontra"
}