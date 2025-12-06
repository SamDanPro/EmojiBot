theme: /

# NLU -> ИНТЕНТЫ и классифицирую по синонимам
# /joy_smiles: 😀😃😄😁😆😂☺️🤩🥳
# /sad_smiles: 🙄😞😔😟😕🙁😩😫😓  
# /angry_smiles: 👿😬😤😡👺💀😠🤯🤨

    state: Start
        q!: $regex</start>
        a: Привет! Я распознаю эмоции по смайлам: радость 😀, грусть 😔, злость 😡. Покажи своё настроение!
        timeout: /End || interval = "5 minutes"
        script:
            $session.lastEmotion = null
            $session.emotionCount = {}
            $session.lastUserEmoji = null
    
    state: Joy
        intent!: /joy_smiles
        timeout: /End || interval = "5 minutes"
        script:
            if (!$session.emotionCount.joy) $session.emotionCount.joy = 0
            $session.emotionCount.joy++
            
            # Фильтр смайлов без повтора
            var joyEmojis = ["😃", "😄", "😁", "😆", "😂", "☺️", "🤩", "🥳"]
            if ($session.lastUserEmoji && joyEmojis.indexOf($session.lastUserEmoji) >= 0) {
                var filtered = []
                for (var i = 0; i < joyEmojis.length; i++) {
                    if (joyEmojis[i] != $session.lastUserEmoji) filtered.push(joyEmojis[i])
                }
                joyEmojis = filtered.length > 0 ? filtered : ["😃"]
            }
            var randomJoy = joyEmojis[Math.floor(Math.random() * joyEmojis.length)]
            $session.lastUserEmoji = $request.query
            
            # Логика ответов по предыдущему состоянию
            if (!$session.lastEmotion) {
                # Первая эмоция
                var responses = [
                    "Первая эмоция: чистая радость! Это очень заразительно " + randomJoy,
                    "Начинаем с радости! Прекрасное настроение " + randomJoy,
                    "Радость с самого начала! Улыбка заразительна " + randomJoy
                ]
                $reactions.answer(responses[Math.floor(Math.random() * responses.length)])
            } else if ($session.lastEmotion == "joy") {
                # Повтор радости
                var responses = [
                    "Настроение стабильно прекрасное " + randomJoy,
                    "Продолжаешь светиться счастьем " + randomJoy,
                    "Позитив на максимуме! " + randomJoy
                ]
                $reactions.answer(responses[Math.floor(Math.random() * responses.length)])
            } else {
                # Переход К грусти/Злость → Радость
                var fromEmo = $session.lastEmotion == "sad" ? "Грусть сменилась радостью\n" : "Злость сменилась радостью\n"
                $reactions.answer(fromEmo + " Настроение резко улучшилось! " + randomJoy)
            }
            $session.lastEmotion = "joy"
    
    state: Sad
        intent!: /sad_smiles
        timeout: /End || interval = "5 minutes"
        script:
            if (!$session.emotionCount.sad) $session.emotionCount.sad = 0
            $session.emotionCount.sad++
            
            var sadEmojis = ["😞", "😔", "😟", "😕", "🙁", "😩", "😫", "😓"]
            if ($session.lastUserEmoji && sadEmojis.indexOf($session.lastUserEmoji) >= 0) {
                var filtered = []
                for (var i = 0; i < sadEmojis.length; i++) {
                    if (sadEmojis[i] != $session.lastUserEmoji) filtered.push(sadEmojis[i])
                }
                sadEmojis = filtered.length > 0 ? filtered : ["😔"]
            }
            var randomSad = sadEmojis[Math.floor(Math.random() * sadEmojis.length)]
            $session.lastUserEmoji = $request.query
            
            if (!$session.lastEmotion) {
                var responses = [
                    "Обнимаю тебя крепко " + randomSad,
                    "Начинаем с грусти. Я рядом с тобой " + randomSad,
                    "Грусть с самого начала. Это пройдёт " + randomSad
                ]
                $reactions.answer(responses[Math.floor(Math.random() * responses.length)])
            } else if ($session.lastEmotion == "sad") {
                var responses = [
                    "Понимаю, тяжело сейчас " + randomSad,
                    "Держись, я с тобой " + randomSad,
                    "Печаль продолжается " + randomSad
                ]
                $reactions.answer(responses[Math.floor(Math.random() * responses.length)])
            } else {
                var fromEmo = $session.lastEmotion == "joy" ? "Радость сменилась грустью\n" : "Злость сменилась грустью\n"
                $reactions.answer(fromEmo + " Что-то расстроило тебя? " + randomSad)
            }
            $session.lastEmotion = "sad"
    
    state: Angry
        intent!: /angry_smiles
        timeout: /End || interval = "5 minutes"
        script:
            if (!$session.emotionCount.angry) $session.emotionCount.angry = 0
            $session.emotionCount.angry++
            
            var angryEmojis = ["😬", "😤", "😡", "👺", "💀", "😠", "🤯", "🤨"]
            if ($session.lastUserEmoji && angryEmojis.indexOf($session.lastUserEmoji) >= 0) {
                var filtered = []
                for (var i = 0; i < angryEmojis.length; i++) {
                    if (angryEmojis[i] != $session.lastUserEmoji) filtered.push(angryEmojis[i])
                }
                angryEmojis = filtered.length > 0 ? filtered : ["😠"]
            }
            var randomAngry = angryEmojis[Math.floor(Math.random() * angryEmojis.length)]
            $session.lastUserEmoji = $request.query
            
            if (!$session.lastEmotion) {
                var responses = [
                    "Первая эмоция: Злость. Что произошло? " + randomAngry,
                    "Начинаем с Злости. Попробуй подышать " + randomAngry,
                    "злость с самого начала. Спокойствие - сила " + randomAngry
                ]
                $reactions.answer(responses[Math.floor(Math.random() * responses.length)])
            } else if ($session.lastEmotion == "angry") {
                var responses = [
                    "Злость нарастает, остынь " + randomAngry,
                    "Понимаю твоё раздражение " + randomAngry,
                    "Попробуй расслабиться " + randomAngry
                ]
                $reactions.answer(responses[Math.floor(Math.random() * responses.length)])
            } else {
                var fromEmo = $session.lastEmotion == "joy" ? "Радость сменилась злостьом\n" : "Грусть сменилась злостью\n"
                $reactions.answer(fromEmo + " Что так сильно разозлило? " + randomAngry)
            }
            $session.lastEmotion = "angry"
    
    state: Text
        event!: noMatch
        a: Понимаю только смайлы радости 😀, грусти 😔, злости 😡. Попробуй ещё!
    
    state: End
        # Таймаут или команды выхода
        event!: timeout
        q: *(*конец*/стоп*/выйти*/закрыть*/пока*)
        script:
            $reactions.answer("Спасибо за беседу! До встречи! 😊")
            $session = {}
            $context = {}
            $response.endSession = true
