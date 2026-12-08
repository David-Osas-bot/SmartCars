<#macro icon name size=16>
<svg width="${size?c}" height="${size?c}" viewBox="0 0 24 24" fill="none" stroke="currentColor"
     stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
    <#switch name>
        <#case "bag"><path d="M6 2 3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><path d="M3 6h18"/><path d="M16 10a4 4 0 0 1-8 0"/><#break>
        <#case "bookmark"><path d="m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z"/><#break>
        <#case "trash"><path d="M3 6h18"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/><#break>
        <#case "tag"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><path d="M7 7h.01"/><#break>
        <#case "lock"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/><#break>
        <#case "shield"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="m9 12 2 2 4-4"/><#break>
        <#case "truck"><path d="M1 3h15v13H1z"/><path d="M16 8h4l3 3v5h-7V8z"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/><#break>
    </#switch>
</svg>
</#macro>

<#macro trust>
<ul class="trust">
    <li><@icon "lock" 20/><span>Secure Paystack</span></li>
    <li><@icon "shield" 20/><span>Warranty</span></li>
    <li><@icon "truck" 20/><span>Insured delivery</span></li>
</ul>
</#macro>

<#macro totals>
<dl class="totals" data-summary>
    <div><dt>Subtotal</dt><dd data-out="subtotal">₦0</dd></div>
    <div data-discount-row hidden><dt>Discount</dt><dd data-out="discount">₦0</dd></div>
    <div><dt>VAT (7.5%)</dt><dd data-out="vat">₦0</dd></div>
    <div><dt>Delivery</dt><dd data-out="delivery">₦0</dd></div>
    <div class="totals__total"><dt>Total</dt><dd data-out="total">₦0</dd></div>
</dl>
</#macro>