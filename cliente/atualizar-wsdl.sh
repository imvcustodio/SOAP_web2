#!/bin/sh
# Baixa o contrato (WSDL + XSD) do servidor em execução para src/main/resources/wsdl.
# Use sempre que o SERVIDOR mudar alguma operação, parâmetro ou classe modelo;
# depois rode "mvn clean compile" para o wsimport gerar as classes de novo.
# Uso: ./atualizar-wsdl.sh [urlBase]   (padrão http://localhost:8080/biblioteca)
set -e
BASE=${1:-http://localhost:8080/biblioteca}
DIR="$(cd "$(dirname "$0")" && pwd)/src/main/resources/wsdl"
for s in autores livros; do
  curl -sf "$BASE/$s?wsdl" | sed "s#$BASE/$s?xsd=1#$s.xsd#" > "$DIR/$s.wsdl"
  curl -sf "$BASE/$s?xsd=1" > "$DIR/$s.xsd"
  echo "Atualizado: $s.wsdl e $s.xsd"
done
