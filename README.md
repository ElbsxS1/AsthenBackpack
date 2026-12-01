# AsthenBackpack

Mochila permanente para o servidor Asthen (Paper 26.3, Java 25). Plugin separado do AsthenEssentials.

- **Um item fixo**, chamado Mochila: botão direito abre. Não pode ser **largado**, **colocado no mapa**, guardado em baú, usado em receita ou bigorna, e não cai ao morrer.
- **Conteúdo** em `backpacks.json`, por conta (UUID): morrer ou cair não perde nada.
- **Uma por conta.** A venda é feita pelo DiscordKitBridge, que chama `grantBackpack` por reflexão.
- **Mochila nas costas** (Java com o pacote de texturas) e ícone para Bedrock via Geyser: veja `resourcepack/`.

## Comandos
- `/mochila` abre a sua mochila.
- `/mochila conceder <jogador>` (permissão `asthenbackpack.admin`, op por padrão) concede a mochila a mão.

## Instalação
1. Coloque `AsthenBackpack-1.0.0.jar` em `plugins/`.
2. Pare o servidor, edite `plugins/AsthenBackpack/config.yml` (veja a seção `backpack`) e ligue de novo.
3. Visual: no `config.yml`, `backpack.pack.enabled: true`, `url` com o link do `AsthenEssentials-Pack.zip` e `sha1` com o valor de `AsthenEssentials-Pack.zip.sha1`.
4. Bedrock: copie `resourcepack/dist/EnderBackpack-Bedrock.mcpack` para `Geyser/packs` e `resourcepack/dist/geyser/asthenessentials_backpack.json` para `Geyser/custom_mappings`. Para a mochila nas costas no Bedrock, instale a extensão GeyserDisplayEntity. **Não testado em servidor.**

## Testes
`./scripts/run-tests.sh` roda os testes do armazenamento (JDK puro). A parte com o Paper é compilada pelo Maven (`mvn package`).
