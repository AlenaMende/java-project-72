@import hexlet.code.model.Url
@import hexlet.code.model.UrlCheck
@param java.util.List<Url> urls
@param java.util.Map<Long, UrlCheck> latestChecks
@param String flashMessage

@template.layout(title = "Сайты", flashMessage = flashMessage, content = @`
<table data-test="urls" class="w-full border-collapse">
    <thead>
        <tr class="border-b">
            <th class="text-left p-2">ID</th>
            <th class="text-left p-2">Имя</th>
            <th class="text-left p-2">Последняя проверка</th>
            <th class="text-left p-2">Код ответа</th>
        </tr>
    </thead>
    <tbody>
        @for(var url : urls)
            !{var check = latestChecks.get(url.getId());}
            <tr class="border-b">
                <td class="p-2">${url.getId()}</td>
                <td class="p-2"><a href="/urls/${url.getId()}" class="text-blue-600">${url.getName()}</a></td>
                <td class="p-2">
                    @if(check != null)
                        ${check.getCreatedAt().toLocalDateTime().toLocalDate().toString()}
                    @endif
                </td>
                <td class="p-2">
                    @if(check != null)
                        ${check.getStatusCode()}
                    @endif
                </td>
            </tr>
        @endfor
    </tbody>
</table>
`)
