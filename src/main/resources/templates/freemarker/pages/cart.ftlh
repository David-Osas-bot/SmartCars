<#import "macros.ftlh" as m>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Your cart | SmartCars</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="/css/cart.css">
</head>
<body>
<main class="page">
    <header class="page__head">
        <h1>Your cart</h1>
        <p data-count>0 cars</p>
    </header>

    <section class="empty" data-empty hidden>
        <div class="empty__icon"><@m.icon "bag" 28/></div>
        <h2>Your cart is empty</h2>
        <p>Find a car you love and add it here.</p>
        <a class="btn" href="/account/orders">Browse cars</a>
    </section>

    <div class="layout" data-filled hidden>
        <section class="panel cart-list" data-list></section>

        <aside class="panel summary">
            <h2>Order summary</h2>
            <@m.totals/>

            <div class="promo">
                <label class="promo__field">
                    <@m.icon "tag"/>
                    <input type="text" placeholder="Promo code" data-promo-input autocomplete="off">
                </label>
                <button type="button" class="btn btn--outline" data-promo-apply>Apply</button>
            </div>
            <p class="small muted" data-promo-msg hidden></p>

            <a class="btn btn--block" href="/account/checkout">Proceed to checkout</a>
            <@m.trust/>
        </aside>
    </div>

    <section class="saved" data-saved hidden>
        <h2>Saved for later</h2>
        <div class="saved__grid" data-saved-grid></div>
    </section>
</main>

<template id="item-tpl">
    <article class="item" data-item>
        <img class="item__img" data-f="image" alt="">
        <div class="item__body">
            <div class="item__top">
                <div>
                    <h3 data-f="name"></h3>
                    <p class="muted small" data-f="subtitle"></p>
                </div>
                <strong class="item__price" data-f="line"></strong>
            </div>

            <label class="check">
                <input type="checkbox" data-addon="warranty">
                <span>Extended 36-month warranty <em data-addon-price="warranty"></em></span>
            </label>
            <label class="check">
                <input type="checkbox" data-addon="insurance">
                <span>Comprehensive insurance (1 yr) <em data-addon-price="insurance"></em></span>
            </label>

            <div class="item__actions">
                <button type="button" class="link" data-action="save"><@m.icon "bookmark"/> Save for later</button>
                <button type="button" class="link" data-action="remove"><@m.icon "trash"/> Remove</button>
            </div>
        </div>
    </article>
</template>

<template id="saved-tpl">
    <article class="saved__card" data-saved-item>
        <img data-f="image" alt="">
        <h3 data-f="name"></h3>
        <p data-f="price"></p>
        <button type="button" class="btn btn--outline btn--block btn--sm" data-action="move">Move to cart</button>
    </article>
</template>

<script src="/js/pages/cart-store.js" defer></script>
<script src="/js/pages/cart.js" defer></script>
</body>
</html>