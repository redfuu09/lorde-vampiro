# Lorde Vampiro

Mod de Minecraft (Fabric) de vampiro inspirado em Skyrim — progressão longa até virar Lorde, magias de sangue e necromancia.

> Feito por Davi Santos ([@redfuu09](https://github.com/redfuu09)), criador do canal [IA na Prática](https://www.youtube.com/@redfuu09), com Muse AI.
> Estado atual: **plano, design e aprovações de modelo, magias, animação de transformação e mordida furtiva** (2026-12-21). Ainda não há código nem jar — as decisões abaixo foram fechadas antes da primeira versão beta.

## Estado e aprovações

Tudo que já foi aprovado pelo Davi fica registrado em **[APROVACOES.md](APROVACOES.md)**, com data, veredito e arquivo, pra consultar depois sem perder decisão.

- ✅ **Modelo 3D final do Lorde (v013)** — aprovado em 2026-12-20: rosto enfurecido, nariz tipo Voldemort, musculatura detalhada, asas encolhidas atrás das costas, proporção humana e olhos vermelhos brilhando no escuro.
- ✅ **Magia Sugar Sangue v002** — aprovada em 2026-12-20: gesto de puxar com sangue escuro, molhado e pingando, fluindo do alvo pra mão.
- ✅ **Magia Explosão de Sangue v001** — aprovada em 2026-12-20: esfera de sangue arremessada que causa dano direto no impacto, expande com dano em área e suga a vida dos atingidos de volta pro Lorde.
- ✅ **Magia Espinho de Sangue v001** — aprovada em 2026-12-20: sangue solidifica em espinhos cristalizados que avançam em leque pra frente, perfuram os inimigos e dissolvem em sangue líquido pingando.
- ✅ **Magia Nuvem de Morcegos v002 (espiral)** — aprovada em 2026-12-20: enxame de 36 morcegos em espiral girando ao redor do Lorde, dando dano nos inimigos próximos e sugando a vida de volta pra ele.
- ✅ **Armas de Sangue (pixel art v006 + animação fluido v001)** — aprovadas em 2026-12-20: espada, paxel, maça e arco de sangue com silhuetas agressivas triangulares e sangue fluido animado escorrendo e pingando em loop.

- ✅ **Layout de Status v007** — aprovado em 2026-12-20 (corrige a v002, desaprovada): status com barra de sangue líquida pixel art e estágio do vampirismo, rodinha de armas e magias com a cabeça do vampiro no centro, árvore de skills com ON/OFF, transição de sangue líquido entre telas e ícones de magia animados no nível das armas.
- ✅ **Transformação v003 (bolha de sangue)** — prévia aprovada em 2026-12-20: bolha esférica de sangue se forma em espiral do pé pra cabeça cobrindo o Steve, rotaciona como buraco negro, colapsa e explode, e o Lorde aparece rugindo de asas abertas.
- ✅ **Modelo e animação de Transformação v012** — aprovados em 2026-12-21 ("top modelo aprovado e animacao de tranformacao aprovado"): rugido fluido com a cabeça balançando, asas que abrem até o final na primeira transformação e recolhem pequenas atrás das costas sem clipar o corpo, mãos com rig de dedos em movimento anatômico e presas sempre visíveis, sem dente sumindo.
- ✅ **Mordida Furtiva v001 (ícone + cena + spec)** — aprovada em 2026-12-21 ("sim"): vale humano e transformado em Lorde; segurar Shift mirando mostra o ícone de mordida sobre o alvo (aldeão, zumbi, esqueleto), a tecla da mordida executa e o alvo perde sangue sem perceber e sem ficar hostil — sem rastros. Tecla e alcance ainda a fechar.
- ✅ **Rugido B (dragão antigo)** — aprovado em 2026-12-20 pelo ouvido: growl de Ender Dragon grave com fundo de Wither bem baixo, tocado por eventos vanilla em camadas no keyframe `lord_roar`, sem embutir áudio da Mojang no jar.

Ordem de trabalho: modelo 3D primeiro, uma coisa de cada vez → animações → programação por último.

## A ideia

Você é mordido por um vampiro e começa como vampiro padrão. A progressão é bem longa, no estilo do nosso mod Simbionte: vai progredindo aos poucos enquanto joga Minecraft, subindo de classe — **Novato → Mestre → Superior → Lorde** — até, no ápice, praticamente resistir ao sol e se transformar na forma de Lorde Vampiro.

## Decisões de design já fechadas

1. **Como vira vampiro:** mordido por um vampiro, começa como vampiro padrão. Evolui para Lorde por upgrades devagar ou por um ritual mais rápido.
2. **Sol:** enfraquece bastante e tira um pouco da regeneração, **sem causar dano**. Dá pra regenerar sugando outros mobs.
3. **Sede:** barra de sangue separada + barra de fome separada — administrar as duas. Carne crua dá um pouco de sangue e pouca fome; carne cozida dá fome e zero sangue.
4. **Beber sangue:** mordida rápida furtiva — aldeão dormindo não percebe e continua dormindo. Já a magia de sugar causa dano de verdade, suga bastante e o alvo percebe e fica hostil.
5. **Forma Lorde:** transforma por botão, com animação do personagem se transformando (um pouco mais lenta que a do Simbionte) e rugido de poder no fim. Gasta sangue e exige um nível mínimo de sangue para transformar.
6. **Voo:** voo livre estilo criativo + planar estilo elytra, reaproveitando as mecânicas do Minecraft; a animação 3D das asas aprimora depois.
7. **Fraquezas:** só o sol. Sem alho, sem estaca de madeira, sem outras fraquezas.
8. **Cura:** poção difícil de fabricar, com processos e rituais. Se curar e depois voltar a ser vampiro, **não perde a progressão**.

## O que vem por aí

- **Skill tree** própria, com habilidades selecionáveis, implementada aos poucos.
- **Magias de sangue** de todos os tipos: sugar sangue, esfera que explode e puxa o sangue dos inimigos, e mais — com animação de sangue bem fluida, parecendo sangue mesmo sendo sugado.
- **Necromancia:** invocar gárgulas, mortos-vivos e esqueletos; bem upado, esqueletos Wither; no ápice, talvez o Wither completo, com upgrade difícil de conseguir.
- **Modelo 3D** do vampiro/Lorde, a partir de referências aprovadas.

## Como este projeto é feito

- Reaproveitar as mecânicas do Minecraft sempre que der, e criar do zero só o que é específico do vampiro — lição aprendida no Simbionte.
- Toda funcionalidade nova nasce com um comando de acesso/teste junto.
- Toda mudança de código atualiza este repositório com o que mudou.
- Design aprovado ≠ implementar ≠ gerar jar.

## Outros mods

Veja os outros projetos no [perfil](https://github.com/redfuu09): Simbionte, Triturador, Aspectos, Baús, Bota Celeste, Tridentes Lendários e mais.
