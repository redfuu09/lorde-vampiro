# PROMPT-tarefa-sugar-fatia1-fitas-2026-12-21

Executando davi_visual_minecraft + anti_hallucination + self-improving-agent.

Estado: **eco aprovado pelo Davi em 2026-12-21 — vermelho vivo brilhante,
conteúdo mais mágico e menos gore (substitui sangue escuro), 5 fitas finas
em espiral. Fatia 1 implementada na fabric.5 (parcial, aguardando teste
em jogo dele).**
Referências: 9 imagens Pinterest enviadas por ele em 2026-12-21 15:04 -03,
salvas e analisadas em
`~/workspace/mods/lorde-vampiro/magias/sugar-sangue-referencias-pinterest-2026-12-21/`
(análise completa em `ANALISE-referencias-sugar-sangue-2026-12-21.md` na mesma pasta).

## Ficha
- **Quero:** refazer o Sugar Sangue (tecla G) como Fatia 1 da biblioteca de
  efeitos: 3–5 fitas finas curvas desenhadas por vértice saindo do peito do
  inimigo até a orbe flutuando acima da mão esquerda levantada, gotas
  viajando nas fitas, pingos caindo com gravidade, em 3ª pessoa legível.
- **Parecido com:** forma das referências do Davi — filete grosso viscoso
  com gota na ponta e brilho molhado (ref08), espiral de fitas finas ao
  redor da mão aberta com orbe pequeno flutuando (ref03), veio escuro
  dentro da fita (ref04), orbe com núcleo claro e casca escura (ref02).
  Técnica geral clean-room do plano nível Hand of God (geometria por
  vértice no cliente, evento pequeno do servidor) — sem copiar código,
  asset ou matemática de terceiros.
- **Não quero:** PNG grande como efeito principal (erro da fabric.3 que o
  Davi apontou); partícula vanilla simples; prévia julgada como jogo;
  mexer em modelo aprovado, armas, tela X ou qualquer peça fora do Sugar.
- **Pronto quando:** (1) no jogo, em 3ª pessoa, apertar G mirando num mob
  mostra fitas curvas contínuas do peito dele até a orbe na mão, sem PNG
  gigante; (2) gotas viajam nas fitas e pingos caem; (3) Davi testa e
  julga o eixo visual, FPS no Ally sem queda perceptível (medir e declarar).
- **Mais importa:** o efeito real dentro do jogo parecer sangue sendo
  puxado, do jeito das referências — não a prévia.

## Eco (a aprovar pelo Davi antes de implementar)
Vou refazer o Sugar com fitas curvas de sangue desenhadas por vértice, do
peito do inimigo até a orbe flutuando na sua mão levantada, com gotas
viajando e pingando. Vai parecer com a ref08 (filete grosso molhado) +
ref03 (espiral na mão aberta), sem os PNGs grandes de hoje. Pronto quando
você apertar G em 3ª pessoa e ver o sangue sendo puxado de verdade. Tá certo?

## Perguntas pro eco (máx. 2, específicas)
1. **Cor:** as referências novas são vermelho vivo brilhante, quase energia
   (ref02/ref03/ref07), mas sua direção aprovada é sangue escuro com brilho
   só molhado, sem neon. No jogo, exemplo concreto: fita escura tipo sangue
   real pingando (direção atual) ou fita vermelha viva brilhando no escuro
   igual à ref03? Muda a cor de todas as magias depois.
2. **Grossura do filete:** ref08 é filete grosso com gota pendurada; ref03
   é fita fina em espiral. No Sugar, você quer 3 filetes grossos puxando
   (mais peso, menos fitas) ou 5 fitas finas em espiral (mais movimento,
   menos peso)?

## Cartão de referência
- Referências Sugar: pasta acima, 9 arquivos com SHA256 na análise.
- Modelo forma Lorde: `modelo-simplificado-v004/lorde-vampiro-simplificado-v004.bbmodel`,
  SHA256 `6486a388526cd3f8ab2fe97b63e80d4bef2d8e97dda0ba705f54c84af4723d1a`
  (conferido nesta sessão) — aprovado, intocado nesta fatia.
- Base de código: fabric.4 parcial (crash/modelo corrigidos, não testada
  em jogo ainda segundo relato anterior — não confirmei nesta sessão).

## Intocáveis
Modelo simplificado v004; direção de arte até o Davi responder a pergunta 1;
stack própria Fabric 26.3; WIP=1 (só Sugar nesta fatia); jar só no ciclo
combinado com jogo fechado; imagens de referência nunca viram textura.

## Passos (só depois do eco aprovado)
1. Biblioteca mínima: fita por vértice (curva entre dois pontos, largura
   variável, textura com veio escuro + brilho molhado), gota viajando na
   curva, orbe simples com núcleo/casca e pulso.
2. Ligar no canal atual do Sugar (G / `/lorde sugar`), mantendo dano,
   sangue, hostilidade e cancelamento já existentes.
3. Remover os PNGs grandes do efeito principal; pingos/respingo ficam
   pequenos e de apoio.
4. Compilar, validar estruturalmente, jar novo com jogo fechado, hash
   conferido na pasta `teste`, GitHub atualizado.
5. Davi testa em 3ª pessoa e manda errinhos; ajustar um eixo por vez.

## Checks de entrega
- [x] Eco aprovado pelo Davi (vermelho vivo mágico; 5 fitas finas)
- [ ] Fitas por vértice no jogo, sem PNG grande — prova: print/vídeo do
      jogo ou veredito do Davi, nunca prévia rotulada como jogo
- [ ] Gotas viajando + pingos caindo
- [ ] FPS medido/declarado no Ally durante o canal
- [ ] Estado nomeado: compilado/validado/testado em jogo/aprovado, sem
      inflar; funcionário pendente declarado se não validar

## Veredito do Davi no vídeo da fabric.5 (2026-12-21) e correção fabric.6
Efeito bom e funcionando, mas: (1) não parece sangue/esfera — precisa
textura específica; (2) orbe não está na mão; (3) animação de mão para
trás esquisita; (4) usa mão esquerda — ação é sempre a DIREITA
(espada/picareta). Correção: animação `sugar_sangue` refeita com
`arm_right` levantado à frente (sinal X negativo no jogo; positivo
jogava pra trás), palma pra cima, esquerdo relaxado; âncora da orbe
recalculada na mão direita pelo yaw do corpo (cliente+servidor);
texturas próprias novas `blood_ribbon.png` 128×32 (veio escuro, brilho
molhado, borda serrilhada) e `blood_orb_fx.png` 64×64 (redemoinho
vermelho vivo, núcleo claro), orbe girando, fita mais larga.

## Veredito fabric.6 e correção fabric.7
Davi escolheu textura A vórtice líquido. Fabric.7: textura A nas
fitas/orbe, pingo/respingo PNG removidos, âncora mão direita mais alta
(1.62/1.48, lateral 0.40/0.35, orbe +0.22), escala 0.45 em 1ª pessoa
pra não tampar a tela. Parcial, aguardando teste em jogo dele.

## Pergunta do Davi e correção fabric.8 — âncora no osso (2026-12-21)
Davi perguntou como Muse identifica a mão e pediu menos correções
repetidas na mesma coisa. Causa honesta: fabric.5–7 ancoravam a orbe
por offset chutado pelo yaw do corpo (frente/lateral/altura fixos),
sem ler o osso — por isso ficava torta a cada ajuste. Fabric.8:
locator vazio `hand_right` filho de `arm_right` no geo (pivô no centro
da palma, geometria aprovada intocada), captura da matriz exata do
osso via PerBoneRender em `preApplyRenderLayers` (caminho provado do
Simbionte); humano/1ª pessoa por cinemática direta do `rightArm`
vanilla real capturado no setupAnim; sem captura fresca o quadro é
pulado, nunca offset chutado. Trava gravada em
`fabric_minecraft_modding` §8: efeito na mão sempre no osso.

## Veredito fabric.8 e correção fabric.9 — 1ª pessoa (2026-12-21)
Davi: 3ª pessoa funcionando muito bem; 1ª pessoa o efeito não aparecia.
Causa (bytecode 26.3): mão de 1ª pessoa é o
`FirstPersonHandsAndItemsRenderer`, que só chama `renderPlayerArm` com
mão principal vazia e não passa pelo `setupAnim` do avatar — captura
vanilla velha/ausente, quadro pulado. Fabric.9: em 1ª pessoa a âncora
é espaço de câmera da mão direita vanilla (base `renderPlayerArm`
0,64 direita / -0,6 baixo / 0,72 frente, puxada p/ 0,44 / -0,34 / 0,80)
convertida pelos vetores reais da câmera; escala 0,45 mantida pra não
tampar. 3ª pessoa intocada (osso `hand_right`). Parcial, aguardando
teste em jogo dele.

## Veredito fabric.9 textura e parada (2026-12-21)
Davi: textura A às vezes quadriculada, quer lisa parecendo líquido de
verdade. Depois mudou: NÃO implementar automaticamente — quer ver/
testar/perguntar antes. Jar parado: nenhuma fabric.10 gerada/instalada,
mod local revertido pra fabric.9 (texturas A 128x32/64, hashes
5adff582/46db21ad). Opções lisas só prévia em
`magias/sugar-orbe-lisa-opcoes-v003/` (A1 vórtice liso, A2 líquido
fluindo, A3 vidro líquido; grade + GIF movimento) e antes/depois em
`magias/sugar-textura-lisa-v002/`. Implementar só após escolha dele.

## Escolha A3.2 e fabric.10 (2026-12-21)
Davi aprovou A3.2 viscoso escuro (opaco, bem avermelhado, pouca
refletividade, veinhas) e mandou colocar. Fabric.10: fita 1024x256 +
orbe 512 da A3.2, `.png.mcmeta` blur=true/clamp=false (filtragem
linear, sem quadriculado), malha da orbe 24x32 (antes 10x14) pra
superficie lisa. Ancora osso hand_right (3a pessoa) e camera 1a
pessoa da fabric.9 intocadas.

## Fabric.11 — A3.2 esfera enrolada (2026-12-21)
Print do Davi na fabric.10: orbe em dois tons chapados, fitas brilhantes
tipo metal. Causa provada: A3.2 desenhada como disco 2D de frente e
enrolada na esfera inteira (centro/borda viram dois lados); emissivo +
luz cheia + esfera interna contraria agravando. Davi aprovou opcao A
("adapta a textura pro modelo") e a previa da esfera ja enrolada
("perfeito", magias/sugar-a32-esfera-v005/). Fabric.11: pele
equiretangular 1024x512 opaca com veinhas (hash d53e9d42) + fita opaca
1024x256 (34ae37e7), esfera externa unica face da frente, escurecimento
de borda + brilho pontual por vertice, fitas/orbe entityTranslucent sem
emissivo forte, luz 0xB000B0, gotas viraram mini-esferas com a mesma
pele. Ancora osso hand_right (3a) e camera (1a) intocadas. Parcial,
aguardando teste em jogo dele.
