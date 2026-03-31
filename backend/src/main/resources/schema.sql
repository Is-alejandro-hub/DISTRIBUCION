IF OBJECT_ID(N'dbo.sp_CrearPedido', N'P') IS NOT NULL
    DROP PROCEDURE dbo.sp_CrearPedido;

EXEC('CREATE PROCEDURE dbo.sp_CrearPedido
    @articulo_id BIGINT,
    @fecha_distribucion VARCHAR(10),
    @tienda_destino NVARCHAR(100),
    @cantidad_piezas INT,
    @estatus NVARCHAR(50),
    @nuevo_id BIGINT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO [pedidos_distribucion]
        (articulo_id, fecha_distribucion, tienda_destino, cantidad_piezas, estatus, fecha_creacion)
    VALUES
        (@articulo_id,
         TRY_CONVERT(DATE, @fecha_distribucion, 23),
         @tienda_destino,
         @cantidad_piezas,
         @estatus,
         GETDATE());

    SET @nuevo_id = SCOPE_IDENTITY();
END');
