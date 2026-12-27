# abstract-lang

Mini Wikifunctions / Abstract Wikipedia for anybody, to anything and for agents


## Prototype

### Usage

```bash
cd pototype
bb -m nlg.cli
# или с кастомными файлами:
bb -m nlg.cli data/sample-ud-tree.edn data/lexicon.edn
```

```
ru => Если очередь сообщений переполнилась, прокси-сервер должен масштабировать воркеров. Балансировщик перезапустит её. Прокси-сервер масштабирует балансировщик.
fr => Si la file de messages est saturée, le serveur proxy doit redimensionner les travailleurs. Le répartiteur la redémarrera. Le serveur proxy redimensionnera le répartiteur.
tp => Poki-toki[:svc/queue] li suli-ike la, ilo[:svc/proxy] o suli e ilo-pali[:svc/workers]. Ilo-wan[:svc/balancer] li open-sin e ona. Ilo[:svc/proxy] li suli e ilo-wan[:svc/balancer].
```


### Structure

prototype/
├── bb.edn                   # Конфиг путей (:paths ["src"]) для Babashka
├── data/
│   ├── lexicon.edn          # Словарь лексем, родов и словоформ (позже заменится на Datalevin)
│   ├── sample-discourse.edn # Демо-пример: память дискурса
│   ├── sample-incident.edn  # Демо-пример: согласование родов, падежей, чисел
│   └── sample-ud-tree.edn   # Демо-пример: входное семантическое UD-дерево
└── src/
    └── nlg/
        ├── core.clj         # Общий движок: рекурсивный обход UD-дерева и согласование
        ├── discourse.clj
        ├── lang/
        │   ├── ru.clj       # Морфология и порядок слов для русского
        │   ├── fr.clj       # Морфология (артикли, причастия) и порядок слов для французского
        │   └── tp.clj       # Грамматика частиц (li, e, la) для Toki Pona IR
        └── cli.clj          # Точка входа (чтение файлов и вывод результата)


