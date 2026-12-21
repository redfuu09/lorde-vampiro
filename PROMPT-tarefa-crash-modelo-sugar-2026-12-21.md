# Prompt detalhado — crash + modelo fora do corpo + Sugar Sangue (2026-12-21)

Fala do Davi traduzida (protocolo fala → prompt, eco aprovado na conversa):

## Ficha
- **Quero:** (1) jogo sem crashar ao bater em inimigo; (2) modelo 3D simplificado v004 dentro/no corpo do personagem, igual ao aprovado; (3) Sugar Sangue refeito do jeito que ele quer, a partir de referência dele.
- **Parecido com:** modelo simplificado v004 aprovado (`modelo-simplificado-v004/lorde-vampiro-simplificado-v004.bbmodel`, SHA256 `6486a388526cd3f8ab2fe97b63e80d4bef2d8e97dda0ba705f54c84af4723d1a`); Sugar: referência a enviar pelo Davi (foto/vídeo/link) — **sem referência, não refazer**.
- **Não quero:** vários PNGs grandes ao mesmo tempo no Sugar; modelo torto/fora do corpo; crash ao atacar.
- **Pronto quando:** bater em inimigo não crasha (causa mostrada); modelo alinhado ao corpo em 3ª pessoa sem Steve vazando e sem pose de rugido travada; Sugar refeito só depois da referência dele, julgado em jogo.
- **Mais importa:** crash e modelo agora; Sugar espera referência.

## Evidência (prints + log do Davi, 2026-12-21 14:44–14:45)
- Crash: `ExceptionInInitializerError` em `LordeWeapons.<clinit>` (linha 43) via `AttackEntityCallback` (`LordeMod.java:173`): `IllegalStateException: This registry can't create intrusive holders` ao criar `Item` fora da fase de registro.
- Prints: `~/workspace/user/media_library/image/image-98e35e64.png` (SHA256 `98e35e64…`) e `image-87774921.png` (SHA256 `87774921…`).

## Intocáveis
- Modelo simplificado v004 aprovado; modelo complicado v013 preservado; armas pixel art v006; rugido B; teclas/números provisórios sem decisão nova do Davi.

## Checks
- [ ] Itens registrados na init do mod (antes de qualquer uso em jogo)
- [ ] Compilado + validado estruturalmente; jar novo na instância `teste`, hash conferido (jogo crashou/fechado)
- [ ] Modelo: Steve escondido na forma Lorde, clip de transformação toca uma vez e cai no idle (sem pose travada)
- [ ] Sugar Sangue **não** refeito nesta fatia — aguardando referência do Davi
- [ ] GitHub atualizado com o que mudou
- [ ] Estado nomeado: parcial até teste em jogo do Davi; funcionário pendente se não validar
