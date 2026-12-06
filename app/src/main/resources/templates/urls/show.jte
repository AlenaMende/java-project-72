@import hexlet.code.model.Url
@import hexlet.code.model.UrlCheck
@param Url url
@param java.util.List<UrlCheck> checks
@param String flashMessage

@template.layout(title = "URL", flashMessage = flashMessage, content = @`
<h1 class="text-3xl font-light mb-6">${url.getName()}</h1>

<!-- Таблица с информацией об URL -->
<table data-test="url" class="w-full border-collapse mb-6">
    <tbody>
        <tr class="border-b">
            <td class="p-2 font-medium">ID</td>
            <td class="p-2">${url.getId()}</td>
        </tr>
        <tr class="border-b">
            <td class="p-2 font-medium">Имя</td>
            <td class="p-2">${url.getName()}</td>
        </tr>
        <tr class="border-b">
            <td class="p-2 font-medium">Дата создания</td>
            <td class="p-2">${url.getCreatedAt().toLocalDateTime().toLocalDate().toString()}</td>
        </tr>
    </tbody>
</table>

<!-- Форма запуска проверки -->
<form method="post" action="/urls/${url.getId()}/checks" class="mb-6">
    <input type="submit" value="Запустить проверку"
           class="cursor-pointer rounded bg-blue-600 px-6 py-2 text-white uppercase hover:bg-blue-700"/>
</form>

<!-- Таблица проверок -->
<table data-test="checks" class="w-full border-collapse">
    <thead>
        <tr class="border-b">
            <th class="text-left p-2">ID</th>
            <th class="text-left p-2">Код ответа</th>
            <th class="text-left p-2">h1</th>
            <th class="text-left p-2">title</th>
            <th class="text-left p-2">description</th>
            <th class="text-left p-2">Дата создания</th>
        </tr>
    </thead>
    <tbody>
        @for(var check : checks)
        <tr class="border-b">
            <td class="p-2">${check.getId()}</td>
            <td class="p-2">${check.getStatusCode()}</td>
            <td class="p-2">${check.getTruncatedH1()}</td>
            <td class="p-2">${check.getTruncatedTitle()}</td>
            <td class="p-2">${check.getTruncatedDescription()}</td>
            <td class="p-2">${check.getCreatedAt().toLocalDateTime().toLocalDate().toString()}</td>
        </tr>
        @endfor
    </tbody>
</table>
`)
