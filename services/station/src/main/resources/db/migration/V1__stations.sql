CREATE TABLE stations (
    id         uuid PRIMARY KEY,
    name       text NOT NULL,
    latitude   double precision NOT NULL CHECK (latitude BETWEEN -90 AND 90),
    longitude  double precision NOT NULL CHECK (longitude BETWEEN -180 AND 180),
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE charge_points (
    id         text PRIMARY KEY,
    station_id uuid NOT NULL REFERENCES stations (id)
);

CREATE INDEX charge_points_station_id ON charge_points (station_id);

CREATE TABLE connectors (
    id               text PRIMARY KEY,
    charge_point_id  text NOT NULL REFERENCES charge_points (id),
    connector_number int  NOT NULL CHECK (connector_number > 0),
    UNIQUE (charge_point_id, connector_number)
);
