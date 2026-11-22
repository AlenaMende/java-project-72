@import hexlet.code.model.Url
@param String flashMessage
@param java.util.List<Url> urls

@template.layout(title = "Сайты", flashMessage = flashMessage, content = @`
<h1 class="text-3xl font-light mb-6">Сайты</h1>
<table data-test="urls" class="w-full border-collapse">
    <thead>
        <tr class="border-b">
            <th class="text-left p-2">ID</th>
            <th class="text-left p-2">Имя</th>
            <th class="text-left p-2">Дата создания</th>
        </tr>
    </thead>
    <tbody>
        @for(var url : urls)
        <tr class="border-b">
            <td class="p-2">${url.getId()}</td>
            <td class="p-2"><a href="/urls/${url.getId()}" class="text-blue-600">${url.getName()}</a></td>
            <td class="p-2">${url.getCreatedAt().toLocalDateTime().toLocalDate().toString()}</td>
        </tr>
        @endfor
    </tbody>
</table>
`)
