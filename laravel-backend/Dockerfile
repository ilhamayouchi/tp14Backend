# Le squelette Laravel est téléchargé à la construction ; overlay/ contient le code du TP
FROM php:8.3-cli-alpine
RUN apk add --no-cache unzip git
COPY --from=composer:2.8 /usr/bin/composer /usr/bin/composer
RUN composer create-project --no-interaction --prefer-dist laravel/laravel /app "^12.0"
COPY overlay/ /app/
WORKDIR /app/public
CMD ["php","-S","0.0.0.0:8000","../vendor/laravel/framework/src/Illuminate/Foundation/resources/server.php"]
