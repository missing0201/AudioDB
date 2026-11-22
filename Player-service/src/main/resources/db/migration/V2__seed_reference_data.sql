INSERT INTO brand (name, origin) VALUES
                                     ('Topping', 'China'),
                                     ('SMSL', 'China'),
                                     ('FiiO', 'China'),
                                     ('iFi Audio', 'United Kingdom'),
                                     ('Schiit', 'United States'),
                                     ('ESS Technology', 'United States'),
                                     ('AKM', 'Japan'),
                                     ('Texas Instruments', 'United States')
ON CONFLICT DO NOTHING;

-- dac chip models
INSERT INTO dac_chip_model (brand_id, model)
SELECT b.id, v.model
FROM (VALUES
          ('ESS Technology', 'ES9038Q2M'),
          ('ESS Technology', 'ES9068AS'),
          ('AKM', 'AK4493SEQ'),
          ('AKM', 'AK4499EX'),
          ('Texas Instruments', 'PCM5102A')
     ) AS v(brand, model)
         JOIN brand b ON b.name = v.brand
ON CONFLICT DO NOTHING;