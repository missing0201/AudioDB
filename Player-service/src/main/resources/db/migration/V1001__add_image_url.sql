-- Optional product photo for each player (a public media-service URL)
ALTER TABLE public.player ADD COLUMN image_url VARCHAR(500);
