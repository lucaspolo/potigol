"""Usa o modo interativo em um terminal de verdade, com setas e acentos.

Uso: python testes/terminal.py COMANDO

Precisa do pacote ptyprocess (Linux e macOS) ou pywinpty (Windows). Os testes em Scala
usam um terminal simulado, que não passa pelo código da JLine de cada sistema.
"""

import os
import queue
import re
import sys
import threading
import time

if os.name == "nt":
    from winpty import PtyProcess
    CIMA, ESQUERDA = "\x1b[A", "\x1b[D"
else:
    from ptyprocess import PtyProcessUnicode as PtyProcess
    CIMA, ESQUERDA = "\x1bOA", "\x1bOD"

LIMITE = 60
CONVITE = "potigol> "
# O terminal do Windows muda de linha posicionando o cursor, e não com uma quebra
POSICAO_DO_CURSOR = re.compile(r"\x1b\[[0-9;]*H")
OUTROS_CODIGOS = re.compile(r"\x1b\[[0-9;?]*[a-zA-Z]|\x1b[=>]|\x1b\][^\x07]*\x07")


def texto_da(tela):
    return OUTROS_CODIGOS.sub("", POSICAO_DO_CURSOR.sub("\n", tela))


class Sessao:
    def __init__(self, comando):
        # O código das setas depende do tipo de terminal, que o GitHub Actions não define
        ambiente = {**os.environ, "TERM": "xterm-256color"}
        self.processo = PtyProcess.spawn([os.path.abspath(comando)], env=ambiente, dimensions=(30, 100))
        self.tela, self.vistos = "", 0
        self.pedacos = queue.Queue()
        threading.Thread(target=self._ler, daemon=True).start()

    def _ler(self):
        try:
            while True:
                self.pedacos.put(self.processo.read(1024))
        except EOFError:
            pass

    def aguardar(self, texto):
        """Espera o texto aparecer depois do último que foi aguardado."""
        limite = time.time() + LIMITE
        while (posicao := texto_da(self.tela).find(texto, self.vistos)) < 0:
            try:
                self.tela += self.pedacos.get(timeout=max(limite - time.time(), 0.01))
            except queue.Empty:
                sys.exit(f"Não apareceu {texto!r}. A tela mostrou: {self.tela!r}")
        self.vistos = posicao + len(texto)

    def digitar(self, teclas, *esperados):
        self.processo.write(teclas)
        for esperado in esperados:
            self.aguardar(esperado)
        print(f"ok: {teclas!r}")


sessao = Sessao(sys.argv[1])
sessao.aguardar(CONVITE)
sessao.digitar("20 + 1\r", "\n21", CONVITE)
sessao.digitar(CIMA + "0\r", "\n30", CONVITE)
sessao.digitar("12" + ESQUERDA + "9\r", "\n192", CONVITE)
sessao.digitar('se 1 > 0 então "maçã" senão "pé" fim\r', "\nmaçã", CONVITE)
sessao.digitar('imprima "Nome: " nome = leia_texto\r', "\nNome: ")
sessao.digitar("João\r", CONVITE)
sessao.digitar("nome\r", "\nJoão", CONVITE)
sessao.digitar("abc\x03", CONVITE)
sessao.digitar(":sair\r")

limite = time.time() + LIMITE
while sessao.processo.isalive():
    if time.time() > limite:
        sys.exit("O modo interativo não terminou com :sair")
    time.sleep(0.1)
