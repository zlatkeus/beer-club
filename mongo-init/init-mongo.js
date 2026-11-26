db = db.getSiblingDB('beerclub_db');

db.createCollection('beers');

db.beers.insertMany([
  {
    name: "Pilsner Urquell",
    description: "Tradycyjny czeski jasny lager o wyrazistej chmielowej goryczce.",
    price: 14.50,
    type: "Pilsner",
    alcohol: 4.4,
    volumeMl: 500,
    available: true,
    _class: "pl.beerclub.beer_club.model.Beer"
  },
  {
    name: "Guinness Extra Stout",
    description: "Ciemne piwo znanej marki o głębokim smaku palonego słodu i nutach kawy.",
    price: 18.00,
    type: "Stout",
    alcohol: 4.2,
    volumeMl: 500,
    available: true,
    _class: "pl.beerclub.beer_club.model.Beer"
  },
  {
    name: "Paulaner Hefe-Weissbier",
    description: "Niemieckie niefiltrowane piwo pszeniczne o aromacie banana i gozdzikow.",
    price: 16.00,
    type: "Wheat",
    alcohol: 5.5,
    volumeMl: 500,
    available: true,
    _class: "pl.beerclub.beer_club.model.Beer"
  },
  {
    name: "BrewDog Punk IPA",
    description: "Klasyczna amerykanska IPA z intensywnym aromatem owocow tropikalnych.",
    price: 19.50,
    type: "IPA",
    alcohol: 5.4,
    volumeMl: 330,
    available: true,
    _class: "pl.beerclub.beer_club.model.Beer"
  },
  {
    name: "Zywiec Jasne Pelne",
    description: "Popularny polski lager o orzezwiajacym i zbalansowanym smaku.",
    price: 11.00,
    type: "Lager",
    alcohol: 5.5,
    volumeMl: 500,
    available: true,
    _class: "pl.beerclub.beer_club.model.Beer"
  }
]);

db.createCollection('users');

db.users.insertMany([
  {
    username: "admin",
    email: "admin@beerclub.pl",
    password: "$2a$10$rsgCZyZ.dC8QUtOyNsoZjOrj4n8msKB3jISDWQlXwmIZBToqLlTNC", // admin123
    name: "Administrator",
    points: 0,
    roles: ["ROLE_ADMIN", "ROLE_EMPLOYEE", "ROLE_CLIENT"],
    coupons: [],
    _class: "pl.beerclub.beer_club.model.User"
  },
  {
    username: "bartender",
    email: "employee@beerclub.pl",
    password: "$2a$10$Ag3MzXvFES4MY35UjT.aEOOHRo3VSAxZVhmjpWc2/GdhOZ1i9oD76", // emp123
    name: "Barman Jan",
    points: 50,
    roles: ["ROLE_EMPLOYEE", "ROLE_CLIENT"],
    coupons: [],
    _class: "pl.beerclub.beer_club.model.User"
  },
  {
    username: "anna",
    email: "anna@gmail.com",
    password: "$2a$10$Rf/ES4n7FaErQBdurhoLkO0g38FfDg1F9098WTl7.Jt8ZsYAj4ioy", // anna123
    name: "Anna Kowalska",
    points: 120,
    roles: ["ROLE_CLIENT"],
    coupons: [],
    _class: "pl.beerclub.beer_club.model.User"
  }
]);
