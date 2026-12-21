# Prompt — implementar repasse skill tree/status/armas (fabric.12, 2026-12-21)

Executando fabric_minecraft_modding + davi_minecraft_mod_studio + anti_hallucination + self-improving-agent.

Davi conferiu o repasse (`REPASSE-skilltree-status-armas-2026-12-21.md`) e mandou:
"eu quero que tudo isso seja implementado dentro do jogo a skill tree, as armas
implementa tudo certinho pra mim".

## Ficha
- Quero: tela fiel ao layout v007 aprovado (status, rodinha 8 fatias com cabeça
  no centro, skill tree 3 ramos ON/OFF), tecla X abrindo de verdade, armas de
  sangue conjuráveis com textura fluido v006/v001.
- Parecido com: `status-layout-v007/grade-status-layout-v007.png` (SHA256 96fc4afe…).
- Não quero: botão vanilla chapado, ícone parado, barra retangular.
- Pronto quando: X abre, abas Status/Rodinha/Skills clicáveis, armas conjuram,
  skills ligam/desligam, jar na instância teste com hash conferido.
- Mais importa: ele conseguir acessar e usar no jogo.

## Causa do X não abrir (provada no options.txt do perfil teste)
Menu estava remapeado para `key.keyboard.keypad.enter` (outras teclas dele:
mordida mouse.5, transformar Z, sugar mouse.4, voo F9 — mantidas). Só o menu
foi restaurado para `key.keyboard.x`, com backup `options.txt.bak-2026-12-21-menuX`.

## Entrega fabric.12 parcial
Compilada/validada estruturalmente, instalada sozinha na instância teste,
NÃO testada em jogo, funcionário pendente. Jar 468.331 bytes,
SHA256 dde0d6b6e4329457657cf8f8fe5b22143c7d8d2679d9c52ec51d5bf5045c486b.
Magias Explosão/Espinho/Nuvem seguem "em produção" na rodinha (só Sugar pronta);
pontos de Essência/custo por nó seguem decisão aberta — selo mostra classe mínima.
