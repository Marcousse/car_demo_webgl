Irányítás:

w - előre
s - tolatás/fék
a - kanyarodás balra
d - kanyarodás jobbra
y - nagyobb gáz
x - kisebb gáz (mivel egy billentyűt nem lehet jobban vagy kevésbé lenyomni, így oldottam meg hogy lehessen gyorsabban/lassabban is menni)
c - kisebb ívben kanyarodás
v - nagyobb ívben kanyarodás

Megvalósított funkciók:

A játékos egy autót irányít egy végtelen, lapos pályán. A pályán vannak labdák amikkel ütközhet. A pálya és az autó/labdák árnyaltak. A különböző objektumok a Scene osztáyban vannak inicializálva.

Heli: A kamera kettő "rugóval" van az autóhoz kötve. Ezeket a RigidLinearSpring és TorsionSpring osztályok valósítják meg. Az előbbi csak egyenesen tud nyúlni, az utóbbi pedig csak forogni tud.

Roller: A Ball osztály egy labda ami mindig a haladás irányában forog. Ütközéskor rugalmasan ütköznek az autóval, és elgurulnak.

Kormány: Az autó kormányozható. A kerekek kanyarodáskor elfordulnak. A forgás sebessége a haladás sebességét figyelembe veszi, meg azt hogy a kerék a kanyar külső vagy belső oldalán van. Nagyobb sebességeknél kicsit driftel. Ezek a funkciók a Car osztályban vannak megvalósítva.