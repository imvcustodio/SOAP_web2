# 📚 Biblioteca – Web Service SOAP (Java)

Trabalho de **Desenvolvimento Web II** – Web Service SOAP em Java com JAX‑WS.

**Temática:** Biblioteca, com duas classes modelo que se relacionam em **N:N**:
- **Autor**: um autor pode escrever vários livros
- **Livro**: um livro pode ter vários autores

📘 **Guia completo do projeto:** [`docs/guia-completo.html`](docs/guia-completo.html): CRUD, os dois projetos,
regras de conexão cliente ↔ servidor, código comentado, simulador interativo, validações, execução e quiz.

📖 **Conceitos SOAP:** [`docs/conceitos-soap.html`](docs/conceitos-soap.html): envelope, WSDL, fluxo de uma chamada.

## Dois projetos independentes

```
SOAP_web2/
├── servidor/                      PROJETO SERVIDOR (publica o Web Service)
│   ├── pom.xml
│   └── src/main/java/br/furb/biblioteca/
│       ├── model/                 Autor, Livro → validação de todos os campos nos sets
│       ├── exception/             CampoObrigatorio, ValorInvalido, RegistroNaoEncontrado, RegraNegocio
│       ├── controller/            AutorController, LivroController → CRUD com Map (simula o banco)
│       ├── service/               AutorWebService(+Impl), LivroWebService(+Impl) → operações SOAP
│       └── publisher/             BibliotecaPublisher → publica em http://localhost:8080/biblioteca
│
├── cliente/                       PROJETO CLIENTE (consome o Web Service)
│   ├── pom.xml                    wsimport gera os stubs a partir do WSDL
│   ├── atualizar-wsdl.sh          baixa o contrato novo quando o servidor muda
│   ├── src/main/resources/wsdl/   contrato: autores.wsdl/.xsd e livros.wsdl/.xsd
│   └── src/main/java/br/furb/biblioteca/cliente/
│       ├── ConexaoSoap            cria os ports e define o endereço do servidor
│       ├── BibliotecaCliente      teste automático de todo o CRUD e das validações
│       ├── ConsoleBiblioteca      menu interativo no console
│       └── Formatador             exibe os objetos retornados
│
├── docs/                          material explicativo (HTML)
└── prints/                        prints do WSDL e dos testes
```

O **cliente não importa nenhuma classe do servidor**. A única coisa que os dois compartilham é o **contrato WSDL**.
No build do cliente, o plugin `jaxws-maven-plugin` (wsimport) lê o WSDL e gera em
`target/generated-sources/wsimport` as classes `AutorService`, `AutorWebService`, `LivroService`,
`LivroWebService`, `Autor`, `Livro` etc., nos pacotes `br.furb.biblioteca.cliente.ws.autor` e `...ws.livro`.

## Tecnologias
- Java 17+ · Maven
- JAX‑WS (Jakarta XML Web Services – Eclipse Metro 4.0.3) · wsimport (`jaxws-maven-plugin`)

## Operações SOAP

| Serviço | Endpoint | Operações |
|---|---|---|
| AutorService | `http://localhost:8080/biblioteca/autores` | `cadastrarAutor`, `buscarAutor`, `listarAutores`, `atualizarAutor`, `excluirAutor`, `listarLivrosDoAutor` |
| LivroService | `http://localhost:8080/biblioteca/livros` | `cadastrarLivro`, `buscarLivro`, `listarLivros`, `atualizarLivro`, `excluirLivro`, `adicionarAutorAoLivro`, `removerAutorDoLivro` |

## Como executar

**1. Servidor** (terminal 1, deixe aberto):
```bash
cd servidor
mvn compile exec:exec
```

**2. WSDL** no navegador (print):
- http://localhost:8080/biblioteca/autores?wsdl
- http://localhost:8080/biblioteca/livros?wsdl

**3. Cliente** (terminal 2):
```bash
cd cliente
mvn compile exec:exec                                   # teste automático
mvn compile exec:exec -Dcliente.args=xml                # idem, mostrando os envelopes SOAP
mvn compile exec:exec -Dexec.mainClass=br.furb.biblioteca.cliente.ConsoleBiblioteca   # menu interativo
```
Servidor em outra máquina: acrescente `-Dservidor.url=http://IP:8080/biblioteca`.

> Pela IDE: abra `servidor/` e `cliente/` como **dois projetos Maven**. No cliente, rode `mvn compile` uma vez
> (ou "Generate Sources") para o wsimport gerar as classes, depois execute os `main`.

O servidor inicia com 2 autores e 2 livros. O teste automático executa todo o CRUD, o relacionamento N:N e
10 casos de erro (retornados como SOAP Fault), e remove o que criou, podendo rodar várias vezes.

## Se o servidor mudar (regra do contrato)
Alterou operação, parâmetro ou classe modelo no servidor? O contrato mudou. Com o servidor rodando:
```bash
cd cliente
./atualizar-wsdl.sh
mvn clean compile
```

### Testando sem o cliente Java (curl / SoapUI / Postman)
```bash
curl -H 'Content-Type: text/xml; charset=utf-8' --data \
'<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:bib="http://biblioteca.furb.br/">
  <soapenv:Body><bib:listarLivros/></soapenv:Body>
</soapenv:Envelope>' http://localhost:8080/biblioteca/livros
```

## Validações (nos sets das classes modelo do servidor)

| Campo | Regra |
|---|---|
| Autor.nome | obrigatório, 3–100 caracteres, apenas letras, espaço, `.` `'` `-` |
| Autor.nacionalidade | obrigatória, 3–50 caracteres |
| Autor.anoNascimento | entre 1000 e o ano atual |
| Livro.titulo | obrigatório, até 150 caracteres |
| Livro.anoPublicacao | entre 1450 e o ano atual |
| Livro.quantidadeExemplares | não negativa |
| id | maior que zero e precisa existir |

## Prints
Coloque na pasta [`prints/`](prints/): `servidor.png`, `wsdl-autores.png`, `wsdl-livros.png`, `cliente.png`,
`cliente-xml.png` (opcional), `console.png` (opcional).
