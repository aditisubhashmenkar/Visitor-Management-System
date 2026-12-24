SocietyVMS - JDBC + MySQL  (Eclipse project; packages: main, helper, dao, pojo)

1. Run database.sql in MySQL (user root, password root):
      mysql -u root -p < database.sql
2. Eclipse: File > Import > General > Existing Projects into Workspace
      > Select archive file > choose this zip > Finish.
3. Add the MySQL driver:
      Download MySQL Connector/J (.jar) and copy it into the lib folder, then
      right-click project > Build Path > Configure Build Path > Libraries
      > Classpath > Add JARs... > SocietyVMS/lib/<connector jar>.
4. Run: Run > Run Configurations > Java Application > SocietyVMS
   (or right-click src/main/Main.java > Run As > Java Application).
   Type your answers in the Eclipse Console tab.

Without Eclipse: double-click run.bat (needs JDK).

Demo logins:
   Admin    admin@society.com   / 123456
   Resident rahul@mail.com      / 1111
   Guard    ramesh@society.com  / 2222
Admin menu option 8 = guard login / logout timing.
