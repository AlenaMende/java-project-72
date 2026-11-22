@param String flashMessage

@template.layout(title = "Анализатор страниц", flashMessage = flashMessage, content = @`
    <div class="mx-auto max-w-3xl rounded-lg border border-gray-200 bg-gray-50 p-10">
    @if(flashMessage != null && !flashMessage.isBlank())
        <div role="alert" class="mb-4 rounded bg-blue-100 p-4 text-blue-700">
            ${flashMessage}
        </div>
    @endif

    <h1 class="text-5xl font-light">Анализатор страниц</h1>
    <p class="mt-2 mb-6 text-xl text-gray-600">
        Бесплатно проверяйте сайты на SEO пригодность
    </p>
    <form action="/urls" method="post" class="flex flex-wrap items-start gap-3">
        <div class="grow">
            <label for="url-name" class="sr-only">Url для проверки</label>
            <input
                id="url-name"
                type="text"
                name="url"
                class="w-full rounded text-lg"
                placeholder="https://www.example.com"
            />
        </div>
        <input
            type="submit"
            class="cursor-pointer rounded bg-blue-600 px-8 py-2 text-lg font-medium text-white uppercase hover:bg-blue-700"
            value="Проверить"
        />
    </form>
</div>
`)
