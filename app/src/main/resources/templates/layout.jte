@import gg.jte.Content
@param String title
@param Content content

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title}</title>
    <link href="/css/main.css" rel="stylesheet" />
</head>
<body class="bg-white">
    <nav class="bg-gray-800 text-white p-4">
        <div class="container mx-auto">
            <a href="/" class="text-xl font-bold">Анализатор страниц</a>
        </div>
    </nav>
    <main class="container mx-auto p-4">
        ${content}
    </main>
</body>
</html>
