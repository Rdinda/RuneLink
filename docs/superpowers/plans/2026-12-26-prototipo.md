# Etapa 1: protótipo do círculo

**Objetivo:** um círculo fechado tira minério de um baú, funde e entrega o lingote em outro, sozinho.

**Design:** [2026-12-26-runelink-design.md](../specs/2026-12-26-runelink-design.md)

## Decisões

- `circle/Tracing` não conhece o mundo: recebe uma função que diz o que há em cada posição. Os testes usam mapas de texto.
- `rune/Rune` é um enum. Uma runa nova é uma constante, uma classe com `cast`, textos, texturas e receita.
- Os avisos são textos traduzíveis enviados ao cliente, então cada jogador lê no próprio idioma.
- As linhas acesas usam textura animada, sem partículas nem luz de bloco, para um círculo grande não pesar.
- Receitas: giz com farinha de osso, argila e lápis-lazúli; runas com laje de pedra lisa, lápis-lazúli e olho de aranha, fornalha ou pena.

## Tarefas

- [x] Repositório a partir do BuildLink, sem MCP, servidor local, página web e Node.js.
- [x] `circle/Tracing`: anel, ordem e falhas. Teste: `TracingTest`.
- [x] `block/`: linha, giz, runa e execução do programa.
- [x] `rune/`: Olho, Chama e Vento.
- [x] `client/RuneHud`: aviso embaixo da mira.
- [x] Texturas, modelos, idiomas, receitas e saques. Teste: `ResourcesTest`.
- [x] `gametest/CircleGameTests`: fusão de ponta a ponta, avisos, conserto, recarga e nada perdido ou duplicado.
