mysql -u root zybooksdb < create_tables.sql
mysql -u root zybooksdb < insert_data.sql
javac *.java
java -cp .:/usr/local/jar/mysql-connector-j-8.0.33.jar GymManagementApp --mysql
