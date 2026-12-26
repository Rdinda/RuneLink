# RuneLink: design

Status: **protótipo implementado em 2026-12-26**. As decisões marcadas com ◆ não estavam na especificação: foram tomadas pelo Claude ao desenhar o protótipo e ainda podem mudar.

## Objetivo

Programar a automação da base desenhando: linhas de giz ligam pedras de runa em um círculo no chão e, fechado e ligado, ele trabalha sozinho em ciclos.

## Vem da especificação

- Minecraft 1.21.1, NeoForge 21.1.268 ou mais novo, Java 21, licença MIT, em inglês e português.
- Giz desenha linhas, runas ficam sobre as linhas, e o círculo fechado é o programa.
- Ciclos espaçados, leitura só quando algo muda e limite de runas por círculo.
- Cada runa mostra, a quem olha, o que está fazendo e por que parou.
- Primeiro protótipo: giz, linha, Olho, Chama e Vento, fundindo minério de um baú para outro.

## Como as linhas são guardadas ◆

Cada pedaço de linha é um bloco fino no mundo, como o pó de redstone. Não há arquivo nem lista à parte: os blocos são a única fonte, então salvar, copiar o mundo e usar `/fill` funcionam sem código próprio.

- A runa ocupa o lugar da linha na célula e conduz como ela. Retirá-la deixa uma falha no desenho.
- Duas células se ligam quando são vizinhas nos quatro lados, na mesma altura. Duas linhas paralelas encostadas se ligam, como no redstone.
- As ligações salvas no bloco servem só para a aparência. A leitura do círculo olha quais blocos estão lá.
- Linha e runa precisam de piso firme. Parede fica para a versão 2, como na especificação.

A alternativa era guardar o desenho em um `SavedData`, com os traços livres. Permitiria curvas, mas exigiria manter duas verdades em sincronia.

## Como um círculo fechado é reconhecido ◆

O desenho é tudo o que está ligado à célula lida. Ele é um círculo quando **todas as células têm exatamente dois vizinhos** e sobra algo dentro. A forma não importa.

- Uma ponta solta ou um desvio é erro, com a posição. Aceitar rabiscos ligados ao anel esconderia o motivo de um programa não rodar.
- O menor círculo tem 3 por 3. Os limites são 128 células e 16 runas.
- Precisa de ao menos uma runa sensora e uma de entrega; sem isso, trabalharia à toa.
- A leitura para a 64 células de distância: em um círculo permitido, nenhuma fica mais longe.
- Se parte do desenho está em chunks não carregados, o círculo espera em vez de adivinhar.

Quando a Bifurcação chegar, ela será a única célula com três vizinhos permitidos.

## Em que ordem as runas rodam ◆

**No sentido horário, visto de cima, a partir do primeiro sensor.** Tocar em qualquer runa liga ou desliga o círculo. Com mais de um sensor, a contagem começa na runa tocada.

- A ordem não depende de quem foi desenhado primeiro nem de qual runa foi tocada, em círculos com um só Olho.
- Trocar Chama e Vento de lugar muda o programa. Por isso a ordem aparece antes de ligar: "Círculo fechado: Olho → Chama → Vento".
- Uma runa que para não interrompe o ciclo: as seguintes também dizem o que lhes faltou.

## O que passa entre as runas ◆

Um plano, não o item. O Olho aponta um item de cada tipo no baú, a Chama troca o resultado pelo fundido, e só o Vento mexe nos baús, em um único tick: confere se o item ainda está lá, simula a entrega, retira e entrega.

Assim, quebrar o círculo, fechar o jogo ou encher o destino no meio do ciclo não perde nem duplica itens, e nada precisa ser salvo além de "este círculo está ligado". Em troca, um ciclo leva um item por vez.

| Runa | Faz | Para quando |
|---|---|---|
| Olho | Lê o baú ao lado | Não há baú, há mais de um ou ele está vazio |
| Chama | Escolhe o primeiro item com receita de fornalha e leva o tempo da receita | Nada chegou ou nada funde |
| Vento | Entrega no baú ao lado | Não há baú, há mais de um, está cheio, o item saiu ou a origem é o próprio destino |

"Baú" é qualquer bloco que guarda itens pela interface do NeoForge, inclusive de mods. Dois ao lado da mesma runa é erro, e não escolha silenciosa.

Quando o Vento não consegue entregar, o plano segue: outro Vento adiante serve de reserva.

## Execução ◆

- Uma das runas é a guardiã: guarda que o círculo está ligado e roda o programa. Cada runa age por 8 ticks, a Chama pelo tempo da receita, e o ciclo descansa 20 ticks.
- Mudar uma linha ou runa agenda uma leitura para o tick seguinte. Sem mudança, nada é relido.
- Um círculo ligado que se quebra fica parado, com o motivo nas runas, e volta sozinho ao ser consertado. Se quem saiu foi a guardiã, ele se desliga e precisa de um novo toque.
- As linhas brilham enquanto o círculo está ligado, e cada runa acende na sua vez.

## Pendências conhecidas

- A Chama não gasta nada até a mana existir e não dá a experiência da fornalha.
- Se o destino não tem lugar para o primeiro item fundível, o círculo espera, mesmo que outro coubesse.

## Etapas

1. Protótipo com giz, linha, Olho, Chama e Vento. **Feito.**
2. Mana com fluxo, vazamento e sobrecarga, com Raiz e Estrela.
3. Lua, Balança, Bifurcação, Portão, Eco, Mão e Pedra da Lembrança.
4. Grimório de copiar e colar, e livro de runas.

Fora do MVP, como na especificação: círculos em parede, um círculo chamar outro, multiplayer avançado e energia de outros mods.
