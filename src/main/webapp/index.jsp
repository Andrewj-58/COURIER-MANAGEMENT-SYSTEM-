<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Send and track parcels"/>
<c:set var="pageNav" value="index"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="hero">
  <div class="wrap">
    <div class="hero-grid">
      <div>
        <h1>Where is your parcel right now?</h1>
        <p class="lead">Book a pickup in two minutes, then follow your parcel stop by stop until it reaches the door.</p>
        <div class="cta-row">
          <a class="btn" href="${ctx}/register.jsp">Book your first courier</a>
          <a class="btn btn-ghost" href="${ctx}/login.jsp">I have an account</a>
        </div>
      </div>

      <div class="label label-box track-box">
        <div class="label-head"><span>Track a shipment</span><span class="mono">CMS-TRK</span></div>
        <div class="label-body">
          <form action="${ctx}/track" method="get" data-validate>
            <div class="field">
              <label for="no">Tracking number</label>
              <input type="text" id="no" name="no" data-rules="required tracking" data-upper
                     placeholder="CMS0000000000" maxlength="13" autocomplete="off">
              <span class="field-error"></span>
            </div>
            <button type="submit" class="btn btn-block">Find my parcel</button>
          </form>
        </div>
        <div class="barcode" aria-hidden="true"></div>
      </div>
    </div>

    <div class="route-strip" aria-hidden="true">
      <span class="stop">Pickup</span><span class="leg"></span>
      <span class="stop">In transit</span><span class="leg"></span>
      <span class="stop">Delivered</span>
    </div>
  </div>
</section>

<section class="band">
  <div class="wrap">
    <h2>How a booking works</h2>
    <ol class="steps">
      <li><h3>Fill in one form</h3><p>Add sender and receiver details, the weight and how fast it should arrive. You see the price before you book.</p></li>
      <li><h3>We collect it</h3><p>Our team picks the parcel up and the status moves to <em>Picked up</em>. Until then you can still cancel.</p></li>
      <li><h3>Follow it home</h3><p>Every scan adds a stop to the tracking timeline, from the hub to the final doorstep.</p></li>
    </ol>
  </div>
</section>

<section class="band">
  <div class="wrap">
    <h2>Pick how fast it travels</h2>
    <div class="services">
      <div class="service"><h3>Standard</h3><div class="price">&#8377;40</div><small>+ &#8377;20 per kg &middot; 3-5 days</small></div>
      <div class="service fast"><h3>Express</h3><div class="price">&#8377;90</div><small>+ &#8377;35 per kg &middot; 1-2 days</small></div>
      <div class="service"><h3>Overnight</h3><div class="price">&#8377;160</div><small>+ &#8377;60 per kg &middot; next morning</small></div>
    </div>
    <p class="muted" style="margin-top:14px">Fragile items add &#8377;30 for extra padding and careful handling.</p>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
