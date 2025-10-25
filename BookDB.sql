-- BookDB.sql
DROP DATABASE IF EXISTS BookDB;
CREATE DATABASE BookDB CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE BookDB;

DROP TABLE IF EXISTS Book;
CREATE TABLE Book (
  BookId INT NOT NULL AUTO_INCREMENT,
  Title VARCHAR(200) NOT NULL,
  Author VARCHAR(200) NOT NULL,
  ReleaseDate DATE,
  Content TEXT,
  PRIMARY KEY (BookId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- sample data
INSERT INTO Book (Title, Author, ReleaseDate, Content) VALUES
('Lập Trình C', 'Nguyễn Văn A', '1995-01-01', 'Nội dung sách Lập Trình C...'),
('Java Programming', 'John Smith', '2020-03-15', 'Nội dung sách Java Programming...'),
('Design Web', 'Mary Jane', '2018-07-10', 'Nội dung sách Design Web...');
