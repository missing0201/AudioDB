INSERT INTO brand (name, origin) VALUES
                                     ('Moondrop','China'), ('7Hz','China'), ('Sennheiser','Germany'),
                                     ('Sony','Japan'), ('Kiwi Ears','China')
ON CONFLICT (name) DO NOTHING;

-- DRIVER TYPES
INSERT INTO driver_type (name) VALUES
                                   ('Dynamic Driver'),
                                   ('Balanced Armature'),
                                   ('Planar Magnetic'),
                                   ('Electrostatic'),
                                   ('Bone Conduction')
ON CONFLICT (name) DO NOTHING;