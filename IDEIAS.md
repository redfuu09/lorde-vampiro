# Lorde Vampiro — ideias e especificações anotadas

Ideias definidas pelo Davi e anotadas para consultar depois. Anotar aqui **não** é aprovação de visual nem autorização para programar: design aprovado ≠ implementar ≠ gerar jar. Cada item diz o que já está decidido e o que falta fechar com ele.

## 2026-12-21 — Mordida Furtiva (ideia/spec definida pelo Davi, visual v001 ✅ aprovado — ver APROVACOES.md)

Nas palavras dele: vale **humano e também transformado em Lorde Vampiro**; segurando **Shift**, aparece um **ícone de mordida sobre o alvo mirado** (aldeão, zumbi, esqueleto etc.); apertar um **botão do teclado** executa a mordida; a mordida furtiva **não deixa rastros** — o alvo sofre dano/suga o sangue, mas **não sabe que sofreu**, não percebe e não fica hostil.

### Como funciona (spec anotada)

1. **Segurar Shift + mirar num alvo válido** (aldeão dormindo ou acordado, zumbi, esqueleto e outros a fechar): o ícone de mordida aparece sobre o alvo mirado, indicando que dá para morder.
2. **Apertar a tecla da mordida** (tecla ainda a definir com o Davi): o vampiro morde o alvo mirado.
3. **Sem rastros:** o alvo toma o dano e tem o sangue sugado (enche a barra de sangue do vampiro), mas **não percebe, não acorda sabendo, não fica hostil** e não aponta o vampiro como agressor. É o oposto da magia Sugar Sangue, em que o alvo percebe e fica hostil.
4. **Vale nas duas formas:** humano (vampiro não transformado) e transformado em Lorde Vampiro.

### Visual v001 ✅ aprovado pelo Davi em 2026-12-21 ("sim")

- **Ícone v001** pixel art 32×32 no padrão aprovado (sangue escuro profundo, osso, dourado): gengiva escura em arco, duas presas longas triangulares com sangue na ponta, dentinhos entre elas e gotas caindo. Versão animada em loop (pulso + gota) e tira de textura 32×512 preparadas.
- **Prévia de cena v001** (mock pixel art, não é o jogo): Shift mirando o aldeão com o ícone sobre ele → tecla da mordida → morde e suga (barra de sangue sobe) → aldeão segue sem saber de nada, sem rastros.
- Arquivos locais em `magias/mordida-furtiva-v001/` (ícone, grade, GIFs, frames e gerador reproduzível), com cópias no PC. Aprovação registrada em `APROVACOES.md` e no README.

### A fechar com o Davi antes de programar

- Qual tecla executa a mordida; alcance máximo da mira; precisa estar atrás/agachado ou só Shift + mira basta.
- Quais alvos valem (aldeão, zumbi, esqueleto, outros jogadores, animais?) e se alvo dormindo muda algo.
- Dano, quantidade de sangue sugado, cooldown e se pode repetir no mesmo alvo.
- Se testemunhas (outros aldeões/guardas) percebem mesmo o alvo não percebendo.
- Nasce com comando de acesso/teste junto, como toda funcionalidade do projeto.

## 2026-12-21 — Magia de sangue REAL (anotado pelo Davi, tratar depois)

Davi testou a fabric.1 e julgou a magia de sangue simples demais, com partículas do Minecraft. Pedido dele: sangue de verdade puxando do inimigo, dando pra ver o sangue e pingando, igual à prévia aprovada — "virar um mago de sangue top". Não é partícula vanilla solta: filetes contínuos do alvo pra mão, gotas com gravidade, respingo/escorrimento/poça, sangue escuro profundo com brilho molhado (direção de arte já aprovada). Vale pra Sugar Sangue e pras outras magias (Explosão, Espinho, Nuvem) quando entrarem. Anotado pra tratar depois da fabric.2; a sequência de transformação da fabric.2 já usa partículas próprias coreografadas nesse espírito.

## 2026-12-21 — Transformação nada seca (reforço do Davi, entra na fabric.2)

Davi reforçou: transformação muito seca não passa. Quer casulo/bolha de sangue envolvendo, explosão tipo buraco negro e aparecer já rugindo pronto pra batalha. Sequência implementada na fabric.2: espiral de sangue pé→cabeça fechando a bolha, rotação/colapso tipo buraco negro sugando, explosão e o modelo simplificado v004 surge rugindo (rugido B em camadas vanilla).
