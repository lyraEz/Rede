# Manutenção

`main` contém os arquivos de manutenção. `repo` contém os índices e APKs usados pelos aplicativos. Os dois ramos mantêm os mesmos arquivos de publicação.

## RedeToons

O código fica em `src/`. O site é um Laravel com Inertia: cada página traz os dados num `<script id="su-page-data">`, e a extensão lê esse JSON.

- Domínio canônico: `https://www.redetoons.eu` (`.org` e `.eu` sem www redirecionam para ele; domínios antigos são mapeados no `normalizeDomain`).
- Catálogo: sliders de `/br` (única página pública). Recentes: `/br/archive`. Busca: `/br/search?q=`. Listagens têm 60 títulos e paginam com `?page=N` (`offset` é ignorado). Filtro de gênero: `genre[]` numérico repetível só no archive (ignorado na busca); a busca sem texto com gênero vira archive filtrado.
- Título e episódios: `/br/titles/{id}-{slug}` e `/br/titles/{id}/season-{n}` (o site remove o slug da URL de temporada).
- Vídeo: a página `/br/watch/{id}?type=tv&e={episódio}` (ou `?type=movie`) traz em `embedUrl` o player `/br/iframe/_su.html?p={token}`. Para episódios, `/api/watch/{id}/next?e={episódio}&lang=br` devolve o mesmo `embedUrl` (com parâmetros extras além de `p`) e um `play.grant`; conteúdo indisponível devolve `{"error":"indisponivel"}` e filme sem `e` devolve `{"error":"parametros"}` — erro literal do site, não é falta de login. A extensão faz o que o player faz: `GET /api/play/{token}` (com `X-SU-Grant` quando há grant) devolve `sources[]` com `src` (MP4), `audio` e `label`. Quando o token vence (`403 {"error":"token"}`), `POST /api/play/renovar` com `{"p": token}` devolve outro. O campo `sx` é uma cópia criptografada que só o Service Worker do site (`su-sw`) toca; a extensão usa `src` e não pede `?sw=1`.
- Sem sessão, archive/busca/título/watch redirecionam para `/login`. Página de login, respostas `401` e páginas da Cloudflare fazem `RedeBrowser` abrir a página num WebView invisível, entrar com a conta salva e esperar a sessão ser aceita (numa página de watch, o player carregar um vídeo, o que confirma a verificação via `/api/play/ticket`). Depois a extensão tenta de novo uma vez. Falhas mostram o erro literal do site e o status HTTP.
- O site carrega `su-guard.js`, que manda a página para o YouTube quando acha que há um depurador aberto (o que acontece num WebView). `RedeBrowser` devolve um script vazio no lugar dele e de `gw.js` e não sai do domínio do site.

Para gerar o APK (Java 17 ou mais recente):

```sh
REDE_KEY_PASS=... python build_extension.py --keystore rede-extensoes.p12 \
    --version 1000-21 --template apk/aniyomi-pt.redetoons-v1000-20.apk
```

O script baixa as ferramentas para `build-tools/.cache`, compila `src/` contra as interfaces em `build-tools/stubs`, reaproveita manifesto e ícone do APK indicado em `--template` e assina com esquema v2. O nome de versão começa com a versão da biblioteca (`14.`), usada pelo NyanTV para reconhecer a extensão.

A chave privada não fica no repositório; guarde o `.p12` e a senha fora dele. A partir da versão 1000-20, o certificado SHA-256 é `2b01b6e87d2727f4a0b7d83edac6bc15aaafcb689dc8f1056346a85f0fe11406` (1000-18/19: `bf9ae854…4724`; 1000-14 a 1000-17: `591ad454…96e3`). A chave da 1000-18 foi perdida, por isso a troca na 1000-20.

Para adicionar uma extensão ao catálogo, coloque o APK em `apk/`, o ícone em `icon/`, atualize `extensions.json` e execute:

```sh
python build_indexes.py
```

O gerador mantém os índices modernos e legados. O endereço `store-v2-1000-7.json` continua atualizado para instalações existentes.
