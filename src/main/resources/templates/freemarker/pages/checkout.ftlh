<#import "macros.ftlh" as m>
<#assign states = ["Abia","Adamawa","Akwa Ibom","Anambra","Bauchi","Bayelsa","Benue","Borno","Cross River","Delta","Ebonyi","Edo","Ekiti","Enugu","FCT Abuja","Gombe","Imo","Jigawa","Kaduna","Kano","Katsina","Kebbi","Kogi","Kwara","Lagos","Nasarawa","Niger","Ogun","Ondo","Osun","Oyo","Plateau","Rivers","Sokoto","Taraba","Yobe","Zamfara"]>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Checkout | SmartCars</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="/css/cart.css">
</head>
<body>
<main class="page">
    <a class="back" href="/account/cart">‹ Back to cart</a>
    <h1 class="page__title">Checkout</h1>

    <ol class="steps" data-steps>
        <li class="is-active"><span>1</span><b>Details</b></li>
        <li><span>2</span><b>Delivery</b></li>
        <li><span>3</span><b>Payment</b></li>
        <li><span>4</span><b>Review</b></li>
    </ol>

    <div class="layout" data-checkout>
        <form class="panel form" id="checkout-form" novalidate>
            <section data-panel="1">
                <h2>Contact &amp; address</h2>
                <div class="grid2">
                    <label>Full name <input name="fullName" required autocomplete="name"></label>
                    <label>Phone <input name="phone" type="tel" required autocomplete="tel"></label>
                </div>
                <label>Email <input name="email" type="email" required autocomplete="email"></label>
                <label>Street address <input name="street" required autocomplete="street-address"></label>
                <div class="grid2">
                    <label>City <input name="city" required autocomplete="address-level2"></label>
                    <label>State
                        <select name="state" required>
                            <#list states as s><option <#if s == "Lagos">selected</#if>>${s}</option></#list>
                        </select>
                    </label>
                </div>
            </section>

            <section data-panel="2" hidden>
                <h2>Delivery</h2>
                <label>Preferred delivery date <input name="deliveryDate" type="date"></label>
                <label>Delivery notes
                    <textarea name="notes" rows="4" placeholder="Landmarks, gate instructions, who will receive the car"></textarea>
                </label>
            </section>

            <section data-panel="3" hidden>
                <h2>Payment</h2>
                <p class="muted">You will be redirected to Paystack to pay
                    <strong data-out="total">₦0</strong> securely. Card details never touch our servers.</p>
            </section>

            <section data-panel="4" hidden>
                <h2>Review</h2>
                <dl class="review" data-review></dl>
            </section>

            <div class="form__actions">
                <button type="button" class="btn btn--outline" data-back disabled>Back</button>
                <button type="button" class="btn" data-next>Continue</button>
            </div>
        </form>

        <aside class="panel summary">
            <h2>Order summary</h2>
            <@m.totals/>
            <@m.trust/>
        </aside>
    </div>

    <section class="panel done" data-done hidden>
        <h2>Order placed</h2>
        <p>Thanks! This is a front-end demo, so nothing was charged.</p>
        <a class="btn" href="/account/orders">View orders</a>
    </section>
</main>

<script src="/js/cart-store.js" defer></script>
<script src="/js/pages/checkout.js" defer></script>
</body>
</html>