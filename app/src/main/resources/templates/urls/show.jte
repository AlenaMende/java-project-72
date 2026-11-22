@import hexlet.code.model.Url
@param String flashMessage
@param Url url

@template.layout(title = "URL", flashMessage = flashMessage, content = @`
<h1 class="text-3xl font-light mb-6">${url.getName()}</h1>
<table data-test="url" class="w-full border-collapse">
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
`)
