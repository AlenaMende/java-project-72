@import gg.jte.Content
@param String title
@param Content content
@param String flashMessage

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
            <a href="/" class="hover:underline">Главная</a>
            <a href="/urls" class="hover:underline">Сайты</a>
        </div>
    </nav>
    <main class="container mx-auto p-4">
        @if(flashMessage != null && !flashMessage.isBlank())
            <div role="alert" class="mb-4 rounded bg-blue-100 p-4 text-blue-700">
                ${flashMessage}
            </div>
        @endif
        ${content}
    </main>
</body>
</html>
