package com.saucedemo.pages;

/** One row in the cart or checkout overview. A record gives equals() for free, so lists compare like toEqual(). */
public record LineItem(String name, int priceCents, int quantity) {}
