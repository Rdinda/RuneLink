<div align="center">

<img src="src/main/resources/runelink.png" width="112" alt="Ícone do RuneLink: um olho violeta aceso, gravado em pedra escura">

# RuneLink

**Desenhe o circuito. Conjure a fábrica.**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-3c8527)
![NeoForge 21.1.268+](https://img.shields.io/badge/NeoForge-21.1.268%2B-d7742f)
![Java 21](https://img.shields.io/badge/Java-21-437291)
![Situação: protótipo](https://img.shields.io/badge/situa%C3%A7%C3%A3o-prot%C3%B3tipo-c48cff)

**Português** · [English](README.md)

[Instalar](#instalar) · [Seu primeiro círculo](#seu-primeiro-círculo) · [Próximos passos](#próximos-passos)

<img src="docs/images/pt-BR/fundindo.jpg" alt="Círculo de giz aceso no chão com três pedras de runa; embaixo da mira, a Runa Chama diz que está fundindo ferro bruto em lingote de ferro">

</div>

<br>

RuneLink é um mod para automatizar sua base desenhando. Linhas de giz ligam pedras de runa no chão, e um círculo fechado é um programa: ele roda sozinho, em ciclos, enquanto as runas acendem uma de cada vez.

Este é o primeiro protótipo. Ele tem o giz, três runas e uma coisa para fazer com elas: um círculo que funde o minério de um baú e entrega em outro.

## Recursos

- **Desenhar é programar:** os blocos no chão são o programa inteiro, sem tela de configuração.
- **Runas que se explicam:** olhe para uma e leia o que ela está fazendo ou por que parou.
- **Nada se perde:** os itens só se movem no instante da entrega, então quebrar o círculo ou fechar o jogo no meio é seguro.
- **Funciona com outros mods:** qualquer bloco que guarda itens serve de baú, e qualquer receita de fornalha pode ser fundida.
- **Em português e inglês:** o mod segue o idioma escolhido no Minecraft.

## Instalar

Você precisa do Minecraft 1.21.1 com o [NeoForge](https://neoforged.net) 21.1.268 ou mais novo da linha 21.1.

Ainda não há versão publicada. Para testar, compile a partir deste repositório com o [JDK 21](https://adoptium.net/temurin/releases/?version=21):

```powershell
.\gradlew build
```

Depois, coloque o `.jar` de `build/libs` na pasta `mods` do jogo ou do modpack. No Linux e no macOS, use `./gradlew`.

## Seu primeiro círculo

1. Use o **Giz Rúnico** no chão para desenhar um anel fechado de qualquer forma, com pelo menos um bloco livre dentro.
2. Coloque uma **Runa Olho**, uma **Runa Chama** e uma **Runa Vento** sobre a linha, nesta ordem, **no sentido horário visto de cima**.
3. Ponha um baú com minério ao lado do Olho, em um lado sem linha, e um baú vazio ao lado do Vento.
4. Olhe para uma runa e confira a ordem: *Círculo fechado: Olho → Chama → Vento*.
5. Clique com o botão direito em qualquer runa para ligar. Repita para desligar.

### As runas

| Runa | O que faz |
|---|---|
| **Olho** | Olha o baú ao lado. O programa começa aqui |
| **Chama** | Funde o primeiro item que tem receita de fornalha, no tempo de uma fornalha |
| **Vento** | Leva o item ao baú ao lado |

Sem a Chama, o círculo só leva itens de um baú para o outro.

### Regras do desenho

- Cada ponto do círculo se liga a exatamente dois outros, na mesma altura. Linhas lado a lado se ligam entre si.
- Os limites são 128 blocos de linha e runas, e 16 runas, por círculo.
- Cada Olho e cada Vento precisa de exatamente um baú ao lado.
- Se uma linha se apaga, o círculo para, diz onde foi e continua sozinho depois de consertado. Só quebrar a runa em que você clicou para ligar o desliga.

### Receitas

Nenhuma tem posição certa na bancada.

| Item | Ingredientes |
|---|---|
| Giz Rúnico (64 usos) | Farinha de Osso, Bola de Argila, Lápis-Lazúli |
| Runa Olho | Laje de Pedra Lisa, Lápis-Lazúli, Olho de Aranha |
| Runa Chama | Laje de Pedra Lisa, Lápis-Lazúli, Fornalha |
| Runa Vento | Laje de Pedra Lisa, Lápis-Lazúli, Pena |

Tudo também está no inventário criativo, na aba RuneLink.

## Próximos passos

Nada disto existe ainda:

- **Mana:** fontes, fluxo e vazamento nas linhas, e feitiços que saem tortos quando há sobrecarga. Até lá, a Chama não gasta nada.
- **Mais runas:** Lua, Balança, Bifurcação, Portão, Eco, Mão, Pedra da Lembrança, Raiz e Estrela.
- **Grimório:** copiar e colar desenhos.
- **Livro de runas:** um tutorial dentro do jogo.

## Contribuir

Veja o [CONTRIBUTING.md](CONTRIBUTING.md), em inglês. Issues e pull requests em português são bem-vindos.

## Licença

O RuneLink está disponível sob a [Licença MIT](LICENSE). O projeto partiu do MDK do NeoForge, também sob MIT: veja [`TEMPLATE_LICENSE.txt`](TEMPLATE_LICENSE.txt).

O RuneLink não é um produto oficial do Minecraft e não tem ligação com a Mojang nem com a Microsoft.
