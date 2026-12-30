// Joins the dev server as a vanilla client (no mod, so it cannot speak the TTS) and checks the
// server side of TTS Chat: /tts selects a voice, a chat line from a TTS player is taken as speech
// (it never reaches the chat; the player is told their client lacks the mod), and /tts off gives
// normal chat back.
// Usage: node bot.js <minecraft version> [port]   exit 0 = passed, 1 = failed
//        node bot.js --check <minecraft version>  exit 0 = this mineflayer knows the version, 2 = not
const mineflayer = require('mineflayer')

const check = process.argv[2] === '--check'
const version = process.argv[check ? 3 : 2]
const port = Number(process.argv[3] || 25565)
const known = mineflayer.testedVersions.includes(version) || require('minecraft-data').supportedVersions.pc.includes(version)
if (check || !known) {
  if (!known) console.log(`mineflayer does not support ${version}`)
  process.exit(known ? 0 : 2)
}

const failures = []
const lines = []
const bot = mineflayer.createBot({ host: '127.0.0.1', port, username: 'TtsBot', version, auth: 'offline' })
bot.on('message', (message) => lines.push(message.toString().trim()))
bot.on('error', (e) => { console.log('bot error: ' + e.message) })
bot.on('kicked', (reason) => { console.log('kicked: ' + reason) })

const sleep = (ms) => new Promise(resolve => setTimeout(resolve, ms))
const has = (text) => lines.some(line => line.includes(text))

async function step (name, send, wait, check) {
  lines.length = 0
  send()
  await sleep(wait)
  const problem = check()
  console.log(`${problem ? 'FAIL' : 'ok  '} ${name}${problem ? ': ' + problem : ''}`)
  if (problem) failures.push(`${name}: ${problem}. Lines: ${JSON.stringify(lines)}`)
}

async function main () {
  await new Promise((resolve, reject) => {
    bot.once('spawn', resolve)
    setTimeout(() => reject(new Error('never spawned')), 120000)
  })
  await sleep(3000)

  await step('/tts ttstool english feminine 1 selects a voice',
    () => bot.chat('/tts ttstool english feminine 1'), 2500,
    () => has('tts.enabled_selection') || has('TTS voice') || has('voice') ? null : 'no confirmation')

  await step('chat from a TTS player is taken as speech (not shown in chat)',
    () => bot.chat('hello speech world'), 3000,
    () => has('hello speech world') ? 'the line reached the chat' : (has('tts.client_missing') || has('needs the TTS Chat mod') ? null : 'no client_missing notice'))

  await step('/tts with no arguments needs the client mod',
    () => bot.chat('/tts'), 2500,
    () => has('tts.client_missing') || has('needs the TTS Chat mod') ? null : 'no client_missing notice')

  await step('invalid variant is rejected',
    () => bot.chat('/tts speechster english feminine 9'), 2500,
    () => has('enabled') ? 'accepted variant 9' : null)

  await step('/tts off',
    () => bot.chat('/tts off'), 2500,
    () => has('tts.disabled') || has('disabled') ? null : 'no confirmation')

  await step('chat is normal again after /tts off',
    () => bot.chat('plain chat line'), 3000,
    () => has('plain chat line') ? null : 'the line did not reach the chat')

  console.log(failures.length === 0 ? 'CLIENT SMOKE OK' : 'CLIENT SMOKE FAILED:\n - ' + failures.join('\n - '))
  bot.quit()
  setTimeout(() => process.exit(failures.length === 0 ? 0 : 1), 1500)
}

main().catch((e) => {
  console.log('CLIENT SMOKE FAILED: ' + e.message)
  process.exit(1)
})
