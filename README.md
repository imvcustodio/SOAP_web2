# 📚 Biblioteca – Web Service SOAP (Java)

Trabalho de **Desenvolvimento Web II** – Web Service SOAP em Java com JAX‑WS.

**Temática:** Biblioteca, com duas classes modelo que se relacionam em **N:N**:
- **Autor**: um autor pode escrever vários livros
- **Livro**: um livro pode ter vários autores

📘 **Guia completo do projeto:** [`docs/guia-completo.html`](docs/guia-completo.html): CRUD, arquitetura, código
comentado, simulador interativo do Web Service, validações, execução e quiz para a arguição.

📖 **Material de conceitos SOAP:** abra [`docs/conceitos-soap.html`](docs/conceitos-soap.html) no navegador
(envelope interativo, WSDL, fluxo de uma chamada, JAX‑WS, SOAP × REST e perguntas para a arguição).

## Tecnologias
- Java 17+
- Maven
- JAX‑WS (Jakarta XML Web Services – Eclipse Metro `jaxws-rt` 4.0.3)

## Estrutura

```
src/main/java/br/furb/biblioteca/
├── model/          Autor, Livro              → validação de todos os campos nos sets
├── exception/      CampoObrigatorio, ValorInvalido, RegistroNaoEncontrado, RegraNegocio
├── controller/     AutorController, LivroController → CRUD com Map (simula o banco)
├── service/        AutorWebService(+Impl), LivroWebService(+Impl) → operações SOAP
├── publisher/      BibliotecaPublisher       → publica o Web Service localmente
└── cliente/        BibliotecaCliente         → aplicação cliente de teste
docs/conceitos-soap.html                     → protótipo explicativo dos conceitos SOAP
docs/guia-completo.html                      → guia completo: CRUD, código, simulador e quiz
prints/                                      → prints do WSDL e dos testes
```

## Operações SOAP

| Serviço | URL | Operações |
|---|---|---|
| AutorService | `http://localhost:8080/biblioteca/autores` | `cadastrarAutor`, `buscarAutor`, `listarAutores`, `atualizarAutor`, `excluirAutor`, `listarLivrosDoAutor` |
| LivroService | `http://localhost:8080/biblioteca/livros` | `cadastrarLivro`, `buscarLivro`, `listarLivros`, `atualizarLivro`, `excluirLivro`, `adicionarAutorAoLivro`, `removerAutorDoLivro` |

## Como executar

**1. Publicar o Web Service** (deixe este terminal aberto):
```bash
mvn compile exec:exec
```

**2. Ver o WSDL** no navegador (tirar print):
- http://localhost:8080/biblioteca/autores?wsdl
- http://localhost:8080/biblioteca/livros?wsdl

**3. Rodar o cliente de teste** (em outro terminal):
```bash
mvn exec:exec -Dexec.mainClass=br.furb.biblioteca.cliente.BibliotecaCliente
```
Para ver também os envelopes SOAP (XML) enviados e recebidos:
```bash
mvn exec:exec -Dexec.mainClass=br.furb.biblioteca.cliente.BibliotecaCliente -Dexec.args.cliente=--xml
```

> Pela IDE (IntelliJ/Eclipse/VS Code): importe como projeto Maven e execute o `main` de
> `BibliotecaPublisher` e depois o de `BibliotecaCliente`.

O servidor já inicia com 2 autores e 2 livros de exemplo. O cliente testa todo o CRUD, o relacionamento N:N
e 10 casos de erro de validação (retornados como SOAP Fault), e ao final remove o que criou, podendo ser
executado várias vezes.

### Testando sem o cliente Java (curl / SoapUI / Postman)
```bash
curl -H 'Content-Type: text/xml; charset=utf-8' --data \
'<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:bib="http://biblioteca.furb.br/">
  <soapenv:Body>
    <bib:listarLivros/>
  </soapenv:Body>
</soapenv:Envelope>' http://localhost:8080/biblioteca/livros
```
No SoapUI: *New SOAP Project* → informe a URL do WSDL.

## Validações

| Campo | Regra |
|---|---|
| Autor.nome | obrigatório, 3–100 caracteres, apenas letras, espaço, `.` `'` `-` |
| Autor.nacionalidade | obrigatória, 3–50 caracteres |
| Autor.anoNascimento | entre 1000 e o ano atual |
| Livro.titulo | obrigatório, até 150 caracteres |
| Livro.isbn | obrigatório, 10 ou 13 dígitos (aceita hífens), não pode repetir |
| Livro.anoPublicacao | entre 1450 e o ano atual |
| Livro.quantidadeExemplares | não negativa |
| id | maior que zero e precisa existir |

## Prints
Coloque na pasta [`prints/`](prints/):
- `wsdl-autores.png` e `wsdl-livros.png`: WSDL aberto no navegador
- `servidor.png`: terminal com o serviço publicado
- `cliente.png`: saída do cliente de teste
- `cliente-xml.png` (opcional): envelopes SOAP com `--xml`
