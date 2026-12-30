# EduTrack Screenshots

This directory is reserved for genuine screenshots captured from a running EduTrack application. No mock or fabricated application screenshots are included.

## Capture checklist

1. **Client menu** — show the Java client's main menu and its available operations.
2. **Batch workflow** — show a successful batch creation and the returned API response.
3. **Student workflow** — show a successful student enrollment with an existing batch ID.
4. **Read workflow** — show the list of batches or students returned by the API.
5. **Validation / business rule** — optionally show a meaningful validation response or the HTTP 409 response when attempting to delete a batch that still has assigned students.

## Suggested filenames

Save PNG or JPG files in this folder using these names:

- `client-menu.png`
- `batch-created.png`
- `student-enrolled.png`
- `records-listed.png`
- `validation-response.png`

Once captured, add the images to the root README with relative Markdown links, for example:

```md
![EduTrack Java client menu](docs/screenshots/client-menu.png)
```

Do not include real student personal information, phone numbers, or email addresses in screenshots. Use sample data.
