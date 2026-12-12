#!/bin/bash
# Executa uma coleção de programas Potigol e compara as saídas com as esperadas.
#
# Uso: testes/corpus.sh PASTA [potigol.jar]
#
# A pasta segue a organização de https://github.com/potigol/beecrowd: para cada
# exemplos/NOME-N.in há um exemplos/NOME-N.out e o programa NOME.poti na pasta acima.
#
# Variáveis: LIMITE (segundos por programa, padrão 20) e PROCESSOS (padrão: núcleos).

if [ $# -lt 1 ] || [ ! -d "$1" ]; then
  echo "Uso: $0 PASTA [potigol.jar]" >&2
  exit 2
fi

export LIMITE=${LIMITE:-20}
JAR=$(realpath "${2:-$(dirname "$0")/../jar/potigol.jar}")
export JAR

sem_espacos_finais() { sed 's/[[:space:]]*$//'; }

verificar() {
  local entrada=$1 esperada programa saida codigo
  esperada=${entrada%.in}.out
  programa=$(basename "$entrada" .in)
  programa=$(dirname "$(dirname "$entrada")")/${programa%-*}.poti

  if [ ! -f "$programa" ]; then
    echo "SEM PROGRAMA $entrada"
    return
  fi
  # O status do pipe seria o do sed, por isso a saída só é normalizada depois
  saida=$(cd "$(dirname "$programa")" && timeout "$LIMITE" java -jar "$JAR" "$programa" < "$entrada" 2> /dev/null)
  codigo=$?
  if [ $codigo -eq 124 ]; then
    echo "DEMOROU      $entrada"
  elif [ "$(sem_espacos_finais <<< "$saida")" = "$(sem_espacos_finais < "$esperada")" ]; then
    echo "OK           $entrada"
  else
    echo "DIFERENTE    $entrada"
  fi
}
export -f verificar sem_espacos_finais

resultado=$(find "$(realpath "$1")" -path '*/exemplos/*.in' -print0 | sort -z |
  xargs -0 -r -n 1 -P "${PROCESSOS:-$(nproc)}" bash -c 'verificar "$1"' _ | sort)

grep -v '^OK ' <<< "$resultado"
total=$(grep -c . <<< "$resultado")
certos=$(grep -c '^OK ' <<< "$resultado")
echo "$certos de $total corretos"
[ "$total" -gt 0 ] && [ "$certos" -eq "$total" ]
