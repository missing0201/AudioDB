-- Optional product photo for each catalogue item (a public media-service URL)
ALTER TABLE public.earphone  ADD COLUMN image_url VARCHAR(500);
ALTER TABLE public.headphone ADD COLUMN image_url VARCHAR(500);
