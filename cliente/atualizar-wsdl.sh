#!/bin/sh
# Baixa o contrato (WSDL + XSD) do servidor em execução para src/main/resources/wsdl.
# A biblioteca tem UM único Web Service, portanto UM único WSDL (biblioteca.wsdl).
# Use sempre que o SERVIDOR mudar alguma operação, parâmetro ou classe modelo;
# depois rode "mvn clean compile" para o wsimport gerar as classes de novo.
# Uso: ./atualizar-wsdl.sh [url]   (padrão http://localhost:8080/biblioteca)
set -e
URL=${1:-http://localhost:8080/biblioteca}
DIR="$(cd "$(dirname "$0")" && pwd)/src/main/resources/wsdl"
curl -sf "$URL?wsdl" | sed "s#$URL?xsd=1#biblioteca.xsd#" > "$DIR/biblioteca.wsdl"
curl -sf "$URL?xsd=1" > "$DIR/biblioteca.xsd"
echo "Atualizado: biblioteca.wsdl e biblioteca.xsd"
