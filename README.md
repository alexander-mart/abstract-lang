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
ru => Если база данных упала, прокси-сервер должен блокировать запросы. Он перезапустит её.
fr => Si la base de données est tombée, le serveur proxy doit bloquer les requêtes. Il la redémarrera.
tp => Poki-sona[:svc/db] li pakala la, ilo[:svc/proxy] o pini e toki[:user/request]. Ona li open-sin e ona.
```


### Structure

prototype/
├── bb.edn                   # Конфиг путей (:paths ["src"]) для Babashka
├── data/
│   ├── lexicon.edn          # Словарь лексем, родов и словоформ (позже заменится на Datalevin)
│   ├── sample-discourse.edn # Демо-пример: память дискурса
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


