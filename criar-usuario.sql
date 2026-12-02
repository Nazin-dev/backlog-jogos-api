-- Execute uma vez, como root, antes de iniciar a aplicação.

CREATE USER IF NOT EXISTS 'backlog_app'@'localhost' IDENTIFIED BY 'Backlog@2026';
ALTER USER 'backlog_app'@'localhost' IDENTIFIED BY 'Backlog@2026';

-- "\_" porque, no GRANT, "_" sozinho é curinga
GRANT ALL PRIVILEGES ON `backlog\_jogos`.* TO 'backlog_app'@'localhost';
