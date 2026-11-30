databaseChangeLog:
  - include:
      file: db/changelog/schema-setup.sql
  - includeAll:
      path: db/changelog/tables/
      relativeToChangelogFile: false